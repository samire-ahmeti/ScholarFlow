package com.scholarflow.ranking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RankingServiceTest {
    @Test void empty() { assertEquals("Pa aplikime",RankingService.readiness(0,0,false)); }
    @Test void pending() { assertTrue(RankingService.readiness(2,1,false).contains("paraprake")); }
    @Test void tieAtQuota() { assertTrue(RankingService.readiness(3,3,true).contains("barazim")); }
    @Test void done() { assertEquals("Vlerësimi ka përfunduar",RankingService.readiness(1,1,false)); }
}
