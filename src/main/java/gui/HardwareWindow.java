package gui;

import com.sun.management.OperatingSystemMXBean;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.lang.management.ManagementFactory;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;
import javax.swing.SwingUtilities;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * A display window that monitors and displays hardware usage.
 * Displays process CPU usage, system RAM usage, JVM heap usage,
 * GPU usage, and GPU VRAM usage, refreshed and polled every second.
 * Monitoring is tied to the window and stops when closed.
 */
public class HardwareWindow extends DisplayWindow {

    private final OperatingSystemMXBean os = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);

    private Metric cpu;
    private Metric ram;
    private Metric heap;
    private Metric gpu;
    private Metric gpuRam;

    private final Timer timer;
    private final ScheduledExecutorService gpuPoller = Executors.newSingleThreadScheduledExecutor( r -> {
        Thread t = new Thread(r, "gpu-poller");
        t.setDaemon(true);
        return t;
    });

    /**
     * Creates a hardware usage window, initializing its metric displays
     * (separate progress indicators for each metric) and the update timer.
     */
    HardwareWindow() {
        super("Hardware Usage");

        timer = new Timer(1000, e -> refresh());
        timer.setInitialDelay(0);

        runOnEdt(() -> {
            cpu = new Metric("Process CPU");
            ram = new Metric("System RAM");
            heap = new Metric("JVM Heap");
            gpu = new Metric("GPU Usage");
            gpuRam = new Metric("GPU VRAM");

            JPanel panel = new JPanel(new GridLayout(0, 1, 8, 12));
            panel.add(cpu.panel);
            panel.add(ram.panel);
            panel.add(heap.panel);
            panel.add(gpu.panel);
            panel.add(gpuRam.panel);

            addComponent(panel);
        });

        onClose(() -> {
            timer.stop();
            gpuPoller.shutdownNow();
        });
    }

    /**
     * {@inheritDoc}
     * Starts the timers responsible for updating hardware metrics.
     */
    @Override
    public void show() {
        super.show();
        timer.start();
        gpuPoller.scheduleAtFixedRate(this::pollGpu, 0, 1, TimeUnit.SECONDS);
    }

    /**
     * {@inheritDoc}
     * Stops the hardware monitoring timers and shuts down the GPU polling
     * executor before disposing.
     */
    @Override
    public void dispose() {
        timer.stop();
        gpuPoller.shutdownNow();
        super.dispose();
    }

    private void refresh() {
        if (os != null) {
            double cpuLoad = os.getProcessCpuLoad();

            if (cpuLoad >= 0) {
                int usage = (int) (cpuLoad * 100);
                cpu.update(usage + "%", usage);
            } else {
                cpu.update("Unavailable", 0);
            }

            long total = os.getTotalPhysicalMemorySize();
            long free = os.getFreePhysicalMemorySize();

            if (total > 0 && free >= 0) {
                long used = total - free;
                ram.update(formatMemory(used) + " / " + formatMemory(total), percentify(used, total));
            } else {
                ram.update("Unavailable", 0);
            }
        } else {
            cpu.update("Unavailable", 0);
            ram.update("Unavailable", 0);
        }

        Runtime runtime = Runtime.getRuntime();

        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();

        heap.update(formatMemory(used) + " / " + formatMemory(max), percentify(used, max));
    }

    private void pollGpu() {
        try {
            Process p = new ProcessBuilder("nvidia-smi", 
                    "--query-gpu=utilization.gpu,memory.used,memory.total",
                    "--format=csv,noheader,nounits").start();

            String line;
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                line = r.readLine();
            }

            String[] parts = line.split(",");
            int util = Integer.parseInt(parts[0].trim());
            long used = Long.parseLong(parts[1].trim()) * 1024 * 1024;
            long total = Long.parseLong(parts[2].trim()) * 1024 * 1024;

            SwingUtilities.invokeLater(() -> {
                gpu.update(util + "%", util);
                gpuRam.update(formatMemory(used) + " / " + formatMemory(total), percentify(used, total));
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                gpu.update("Unavailable", 0);
                gpuRam.update("Unavailable", 0);
            });
        }
    }

    private static int percentify(long used, long total) {
        if (total <= 0) {
            return 0;
        } // super edge case
        return (int) Math.min(100, used * 100.0 / total);
    }

    private static String formatMemory(long bytes) {
        double mb = bytes / (1024.0 * 1024);
        return mb >= 1024 ? String.format("%.1f GB", mb / 1024) : String.format("%.0f MB", mb);
    }

    private static class Metric {

        private final JPanel panel = new JPanel(new BorderLayout(8, 4));
        private final JLabel value = new JLabel("Waiting...");
        private final JProgressBar bar = new JProgressBar(0, 100);

        Metric(String name) {
            JPanel heading = new JPanel(new BorderLayout());

            heading.add(new JLabel(name), BorderLayout.WEST);
            heading.add(value, BorderLayout.EAST);

            panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            panel.add(heading, BorderLayout.NORTH);
            panel.add(bar, BorderLayout.CENTER);
        }

        void update(String text, int percentage) {
            value.setText(text);
            bar.setValue(Math.max(0, Math.min(percentage, 100)));
        }
    }
}
