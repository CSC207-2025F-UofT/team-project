# Reports this computer's position from the Windows location service, one line at a time:
#   FIX <latitude> <longitude> <accuracy in metres> <time of the fix, in milliseconds since 1970>
#   DENIED        location is turned off for desktop apps in Windows settings
#   UNAVAILABLE   Windows has no position to give at the moment
#   WAITING       nothing new; shows only that this helper is still running
# Windows decides whether desktop apps may know the position. Nothing here can override that setting.
$ErrorActionPreference = 'Stop'
$application = PARENT_PID
Add-Type -AssemblyName System.Device
$plain = [Globalization.CultureInfo]::InvariantCulture
$watcher = New-Object System.Device.Location.GeoCoordinateWatcher([System.Device.Location.GeoPositionAccuracy]::High)
[void]$watcher.TryStart($false, [TimeSpan]::FromSeconds(10))
$reported = ''
$asked = [DateTime]::UtcNow
try {
    while ($true) {
        # When the application has gone, so should this helper. Writing to a closed pipe also ends it.
        if (-not (Get-Process -Id $application -ErrorAction SilentlyContinue)) { break }
        if ($watcher.Permission -eq 'Denied') {
            [Console]::Out.WriteLine('DENIED')
            break
        }
        $position = $watcher.Position
        $place = $position.Location
        $line = 'WAITING'
        if ($watcher.Status -eq 'Ready' -and -not $place.IsUnknown) {
            $accuracy = $place.HorizontalAccuracy
            if ([double]::IsNaN($accuracy) -or $accuracy -lt 0) { $accuracy = 0 }
            $line = 'FIX {0} {1} {2} {3}' -f $place.Latitude.ToString('R', $plain),
                $place.Longitude.ToString('R', $plain), $accuracy.ToString('R', $plain),
                $position.Timestamp.ToUnixTimeMilliseconds()
        } elseif ($watcher.Status -eq 'Disabled') {
            $line = 'UNAVAILABLE'
        }
        if ($line -eq $reported) { $line = 'WAITING' } else { $reported = $line }
        [Console]::Out.WriteLine($line)
        # A computer that is not moving gets no new fixes by itself, so a fresh one is asked for now and then.
        if (([DateTime]::UtcNow - $asked).TotalSeconds -ge 20) {
            $watcher.Stop()
            [void]$watcher.TryStart($false, [TimeSpan]::FromSeconds(10))
            $asked = [DateTime]::UtcNow
        }
        Start-Sleep -Milliseconds 1000
    }
} finally {
    $watcher.Stop()
    $watcher.Dispose()
}
