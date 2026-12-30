package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

class ConcurrentWorkerTest {
    @Test
    void givenAJobAndTwoWorkers_whenWorkersAreStarted_thenOnlyOneWorkerShouldClaimTheJob() {
        fail();
    }

    @Test
    void givenAJobAndTwoWorkers_whenWorkersAreStarted_thenJobShouldRunExactlyOnce() {
        fail();
    }

    @Test
    void givenAJobAndTwoWorkers_whenWorkersAreStarted_thenClaimLoserWorkerShouldNotBlock() {
        fail();
    }

    @Test
    void givenMultipleWorkers_whenRegisteringHandlers_thenTheyCanHaveSameJobType() {
        fail();
    }

    @Test
    void givenMultipleWorkers_whenMultipleJobsAreProvided_thenEachJobRunsExactlyOnce() {
        fail();
    }

    @Test
    void givenJobClaimedByAWorker_whenOtherWorkersTryToClaim_thenJobIsNotClaimed() {
        fail();
    }

    @Test
    void givenTwoWorkersWithDifferentTypes_whenStarted_thenWorkersRunOnlyTheirRegisteredJobTypes() {
        fail();
    }
}
