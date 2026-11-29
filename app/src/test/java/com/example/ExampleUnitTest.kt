package com.example

import com.example.data.CompostSimulationModel
import com.example.data.StatusLevel
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun optimalCompostingProducesAerobicThermophilicPhase() {
    val res = CompostSimulationModel.simulate(2.5, 55, 3)
    assertEquals(29.4, res.cnRatio, 0.2)
    assertEquals(58.0, res.peakTemp, 0.2)
    assertEquals(24, res.matureDays)
    assertEquals(StatusLevel.OK, res.statusLevel)
    assertEquals(43, res.tempCurve.size)
  }

  @Test
  fun sealedWetPileTriggersAnaerobicCondition() {
    val res = CompostSimulationModel.simulate(0.5, 80, 0)
    assertTrue(res.isAnaerobic)
    assertEquals(StatusLevel.ERR, res.statusLevel)
  }

  @Test
  fun dryPileSlowsDecomposition() {
    val res = CompostSimulationModel.simulate(3.0, 25, 2)
    assertFalse(res.isAnaerobic)
    assertEquals(StatusLevel.WARN, res.statusLevel)
    assertTrue(res.matureDays > 42)
  }

  @Test
  fun simplifiedRatioCalculationWorksAccurately() {
    assertEquals(1 to 3, CompostSimulationModel.simplifiedRatio(2.5, 7.5))
    assertEquals(1 to 4, CompostSimulationModel.simplifiedRatio(2.0, 8.0))
  }
}
