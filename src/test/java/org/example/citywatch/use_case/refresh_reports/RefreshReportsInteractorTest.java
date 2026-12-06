package org.example.citywatch.use_case.refresh_reports;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.IncidentUpdate;
import org.example.citywatch.test_support.FakeIncidentFeed;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.SampleReports;
import org.example.citywatch.use_case.gateway.CachedIncident;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentCache;
import org.example.citywatch.use_case.gateway.IncidentFeed;
import org.example.citywatch.use_case.gateway.IncidentFetchResult;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsOutputData.Outcome;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsOutputData.SourceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.example.citywatch.entity.IncidentSource.TORONTO_ROAD;
import static org.example.citywatch.entity.IncidentSource.TTC;
import static org.example.citywatch.test_support.SampleReports.FIRST;
import static org.example.citywatch.test_support.SampleReports.ROAD_KEY;
import static org.example.citywatch.test_support.SampleReports.SECOND;
import static org.junit.jupiter.api.Assertions.*;

public class RefreshReportsInteractorTest {
    private static final Instant THIRD = SECOND.plusSeconds(3600);
    private static final IncidentKey EXTRA_TTC_KEY = new IncidentKey(TTC, "456");

    private FakeIncidentFeed roadFeed;
    private FakeIncidentFeed ttcFeed;
    private InMemoryIncidentCache cache;
    private RecordingOutput output;
    private RefreshReportsInteractor interactor;

    //SETUP

    @BeforeEach
    void setUp() {
        roadFeed = new FakeIncidentFeed(IncidentFetchResult.complete(SampleReports.roadBefore()));
        ttcFeed = new FakeIncidentFeed(IncidentFetchResult.complete(SampleReports.ttc()));
        cache = new InMemoryIncidentCache();
        output = new RecordingOutput();
        interactor = interactorWith(cache);
    }

    //TESTS

    /**
     * Tests that the first successful refresh stores each source's snapshot
     * as a baseline without recording any updates.
     */
    @Test
    void firstRefreshEstablishesBaselineForEachSource() {
        interactor.refresh();

        assertEquals(1, output.calls);
        assertEquals(List.of(TORONTO_ROAD, TTC), sourcesInOrder());
        for (SourceResult result : output.data.results) {
            assertEquals(Outcome.REFRESHED, result.outcome);
            assertTrue(result.message.isEmpty());
            assertEquals(Optional.of(FIRST), result.lastSuccessfulRetrieval);
            assertEquals(0, result.updatesRecorded);
        }
        assertTrue(cache.getLatestSnapshot(TORONTO_ROAD).isPresent());
        assertTrue(cache.getLatestSnapshot(TTC).isPresent());
        assertTrue(cache.find(ROAD_KEY).orElseThrow().getUpdates().isEmpty());
    }

    /**
     * Tests that a later successful refresh replaces the snapshot
     * and records the detected change.
     */
    @Test
    void laterRefreshUpdatesSnapshotAndRecordsChanges() {
        interactor.refresh();
        roadFeed.setResult(IncidentFetchResult.complete(SampleReports.roadAfter()));
        interactor.refresh();

        assertEquals(2, output.calls);
        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.REFRESHED, road.outcome);
        assertEquals(1, road.updatesRecorded);
        assertEquals(Optional.of(SECOND), road.lastSuccessfulRetrieval);
        assertEquals(SECOND, cache.getLatestSnapshot(TORONTO_ROAD).orElseThrow().getRetrievedAt());

        List<IncidentUpdate> history = cache.find(ROAD_KEY).orElseThrow().getUpdates();
        assertEquals(1, history.size());
        assertEquals(IncidentUpdate.Kind.CHANGED, history.get(0).getKind());
        assertEquals(Set.of("description"), history.get(0).getChangedFields().keySet());

        SourceResult ttc = result(TTC);
        assertEquals(Outcome.REFRESHED, ttc.outcome);
        assertEquals(0, ttc.updatesRecorded); //same alert again, nothing changed
    }

    /**
     * Tests that a failed source keeps its previous snapshot, retrieval time and listing
     * while the other source still commits its new snapshot.
     */
    @Test
    void failedSourceKeepsPreviousDataWhileOtherSourceCommits() {
        interactor.refresh();
        roadFeed.setResult(IncidentFetchResult.failed(TORONTO_ROAD, "Server unavailable"));
        ttcFeed.setResult(IncidentFetchResult.complete(ttcWithExtraAlert()));
        interactor.refresh();

        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.FAILED, road.outcome);
        assertEquals(Optional.of("Server unavailable"), road.message);
        assertEquals(Optional.of(FIRST), road.lastSuccessfulRetrieval);
        assertEquals(0, road.updatesRecorded);
        assertEquals(FIRST, cache.getLatestSnapshot(TORONTO_ROAD).orElseThrow().getRetrievedAt());
        CachedIncident roadReport = cache.find(ROAD_KEY).orElseThrow();
        assertTrue(roadReport.getListed());
        assertTrue(roadReport.getUpdates().isEmpty());

        SourceResult ttc = result(TTC);
        assertEquals(Outcome.REFRESHED, ttc.outcome);
        assertEquals(1, ttc.updatesRecorded);
        assertEquals(Optional.of(SECOND), ttc.lastSuccessfulRetrieval);
        assertEquals(IncidentUpdate.Kind.NEWLY_OBSERVED,
                cache.find(EXTRA_TTC_KEY).orElseThrow().getUpdates().get(0).getKind());
    }

    /**
     * Tests that an incomplete response does not run change detection,
     * so reports missing from it are not marked as no longer listed.
     */
    @Test
    void incompleteResponseSkipsDetectionAndKeepsPreviousSnapshot() {
        interactor.refresh();
        roadFeed.setResult(IncidentFetchResult.incomplete(TORONTO_ROAD, "Response was cut off"));
        interactor.refresh();

        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.INCOMPLETE, road.outcome);
        assertEquals(Optional.of("Response was cut off"), road.message);
        assertEquals(Optional.of(FIRST), road.lastSuccessfulRetrieval);

        IncidentSnapshot kept = cache.getLatestSnapshot(TORONTO_ROAD).orElseThrow();
        assertEquals(FIRST, kept.getRetrievedAt());
        assertEquals(1, kept.getIncidents().size());
        CachedIncident roadReport = cache.find(ROAD_KEY).orElseThrow();
        assertTrue(roadReport.getListed());
        assertTrue(roadReport.getUpdates().isEmpty());
    }

    /**
     * Tests that a source which has never succeeded reports no retrieval time
     * and stays awaiting its first snapshot.
     */
    @Test
    void sourceThatNeverSucceededHasNoRetrievalTime() {
        roadFeed.setResult(IncidentFetchResult.failed(TORONTO_ROAD, "Server unavailable"));
        interactor.refresh();

        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.FAILED, road.outcome);
        assertTrue(road.lastSuccessfulRetrieval.isEmpty());
        assertTrue(cache.getLatestSnapshot(TORONTO_ROAD).isEmpty());
        assertEquals(Outcome.REFRESHED, result(TTC).outcome);
    }

    /**
     * Tests that a failed cache write reports FAILED and keeps the previous data,
     * while the other source still commits.
     */
    @Test
    void storageFailureReportsFailedAndKeepsPreviousData() {
        interactor.refresh(); //baseline with a working cache

        interactor = interactorWith(new FailingCommitCache(cache, TORONTO_ROAD));
        roadFeed.setResult(IncidentFetchResult.complete(SampleReports.roadAfter()));
        interactor.refresh();

        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.FAILED, road.outcome);
        assertTrue(road.message.orElseThrow().startsWith("Could not save reports"));
        assertEquals(Optional.of(FIRST), road.lastSuccessfulRetrieval);
        assertEquals(FIRST, cache.getLatestSnapshot(TORONTO_ROAD).orElseThrow().getRetrievedAt());
        assertTrue(cache.find(ROAD_KEY).orElseThrow().getUpdates().isEmpty());

        assertEquals(Outcome.REFRESHED, result(TTC).outcome);
    }

    /**
     * Tests that an adapter throwing unexpectedly only fails its own source.
     */
    @Test
    void unexpectedAdapterErrorOnlyFailsThatSource() {
        IncidentFeed broken = new IncidentFeed() {
            @Override public IncidentSource getSource() { return TORONTO_ROAD; }
            @Override public IncidentFetchResult fetch() { throw new IllegalStateException("Parser bug"); }
        };
        interactor = new RefreshReportsInteractor(List.of(broken, ttcFeed), cache,
                new ReportChangeDetector(), output);

        interactor.refresh(); //logs a WARNING with a stack trace; that is expected

        SourceResult road = result(TORONTO_ROAD);
        assertEquals(Outcome.FAILED, road.outcome);
        assertEquals(Optional.of("Unexpected error while refreshing"), road.message);
        assertEquals(Outcome.REFRESHED, result(TTC).outcome);
    }

    /**
     * Tests that a report which disappears and later comes back is recorded
     * as NO_LONGER_LISTED and then RELISTED, not as a new report.
     */
    @Test
    void reportThatReturnsAfterDisappearingIsRecordedAsRelisted() {
        interactor.refresh();
        roadFeed.setResult(IncidentFetchResult.complete(
                new IncidentSnapshot(TORONTO_ROAD, SECOND, List.of())));
        interactor.refresh();
        roadFeed.setResult(IncidentFetchResult.complete(
                new IncidentSnapshot(TORONTO_ROAD, THIRD, List.of(SampleReports.road("One lane closed")))));
        interactor.refresh();

        CachedIncident report = cache.find(ROAD_KEY).orElseThrow();
        assertTrue(report.getListed());
        assertEquals(List.of(IncidentUpdate.Kind.NO_LONGER_LISTED, IncidentUpdate.Kind.RELISTED),
                kinds(report.getUpdates()));
    }

    /**
     * Tests that both sources are fetched at the same time: each fake feed waits until
     * the other has also started, which only happens if the fetches overlap.
     */
    @Test
    void fetchesSourcesAtTheSameTime() {
        CountDownLatch bothStarted = new CountDownLatch(2);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            interactor = new RefreshReportsInteractor(
                    List.of(waitForOther(roadFeed, bothStarted), waitForOther(ttcFeed, bothStarted)),
                    cache, new ReportChangeDetector(), output, pool);
            interactor.refresh();
        } finally {
            pool.shutdownNow();
        }

        assertEquals(Outcome.REFRESHED, result(TORONTO_ROAD).outcome);
        assertEquals(Outcome.REFRESHED, result(TTC).outcome);
    }

    @Test
    void rejectsTwoFeedsForTheSameSource() {
        FakeIncidentFeed another = new FakeIncidentFeed(
                IncidentFetchResult.complete(SampleReports.roadAfter()));
        assertThrows(IllegalArgumentException.class, () -> new RefreshReportsInteractor(
                List.of(roadFeed, another), cache, new ReportChangeDetector(), output));
    }

    @Test
    void rejectsNoFeeds() {
        assertThrows(IllegalArgumentException.class, () -> new RefreshReportsInteractor(
                List.of(), cache, new ReportChangeDetector(), output));
    }

    //HELPERS

    /**
     * Wraps a feed so its fetch only proceeds once every feed sharing the latch has started.
     * Fails after 5 seconds instead of hanging if the fetches run one after another.
     */
    private static IncidentFeed waitForOther(IncidentFeed delegate, CountDownLatch bothStarted) {
        return new IncidentFeed() {
            @Override
            public IncidentSource getSource() {
                return delegate.getSource();
            }

            @Override
            public IncidentFetchResult fetch() {
                bothStarted.countDown();
                try {
                    if (!bothStarted.await(5, TimeUnit.SECONDS)) {
                        return IncidentFetchResult.failed(getSource(), "Fetches did not overlap");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return IncidentFetchResult.failed(getSource(), "Interrupted");
                }
                return delegate.fetch();
            }
        };
    }

    private RefreshReportsInteractor interactorWith(IncidentCache incidentCache) {
        return new RefreshReportsInteractor(List.of(roadFeed, ttcFeed), incidentCache,
                new ReportChangeDetector(), output);
    }

    private SourceResult result(IncidentSource source) {
        return output.data.results.stream()
                .filter(r -> r.source.equals(source.name()))
                .findFirst()
                .orElseThrow();
    }

    private List<IncidentSource> sourcesInOrder() {
        List<IncidentSource> sources = new ArrayList<>();
        for (SourceResult result : output.data.results) {
            sources.add(IncidentSource.valueOf(result.source));
        }
        return sources;
    }

    private static List<IncidentUpdate.Kind> kinds(List<IncidentUpdate> updates) {
        List<IncidentUpdate.Kind> kinds = new ArrayList<>();
        for (IncidentUpdate update : updates) {
            kinds.add(update.getKind());
        }
        return kinds;
    }

    /**
     * The sample TTC alert plus a second one, retrieved at SECOND.
     */
    private static IncidentSnapshot ttcWithExtraAlert() {
        Incident original = SampleReports.ttc().getIncidents().get(0);
        Incident extra = Incident.builder(EXTRA_TTC_KEY, "Second sample disruption").build();
        return new IncidentSnapshot(TTC, SECOND, List.of(original, extra));
    }

    /**
     * Records what the interactor presents.
     */
    private static final class RecordingOutput implements RefreshReportsOutputBoundary {
        int calls;
        RefreshReportsOutputData data;

        @Override
        public void presentRefresh(RefreshReportsOutputData data) {
            calls++;
            this.data = data;
        }
    }

    /**
     * Wraps a cache and fails every commit for one source, leaving the wrapped data unchanged.
     */
    private static final class FailingCommitCache implements IncidentCache {
        private final IncidentCache delegate;
        private final IncidentSource failFor;

        FailingCommitCache(IncidentCache delegate, IncidentSource failFor) {
            this.delegate = delegate;
            this.failFor = failFor;
        }

        @Override
        public Optional<IncidentSnapshot> getLatestSnapshot(IncidentSource source) throws DataAccessException {
            return delegate.getLatestSnapshot(source);
        }

        @Override
        public Optional<CachedIncident> find(IncidentKey key) throws DataAccessException {
            return delegate.find(key);
        }

        @Override
        public void commit(IncidentSnapshot snapshot, List<IncidentUpdate> updates) throws DataAccessException {
            if (snapshot.getSource() == failFor) {
                throw new DataAccessException("Disk full");
            }
            delegate.commit(snapshot, updates);
        }
    }
}
