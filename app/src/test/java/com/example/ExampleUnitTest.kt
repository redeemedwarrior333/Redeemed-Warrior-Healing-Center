package com.example

import com.example.data.model.AcademySeedData
import com.example.data.model.HealingToolType
import com.example.data.model.JournalCategory
import com.example.data.model.OhanaBoard
import com.example.data.model.PayPalUrlValidator
import com.example.data.model.SubscriptionTier
import com.example.data.repository.WarriorAiRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `academy seed curriculum has four courses and all lessons`() {
    val courses = AcademySeedData.defaultCourses()
    assertEquals(4, courses.size)
    val totalLessons = courses.sumOf { AcademySeedData.defaultLessonsForCourse(it.id).size }
    assertTrue("Expected full curriculum of lessons", totalLessons >= 24)
  }

  @Test
  fun `all ten specialized AI tools are defined`() {
    assertEquals(10, HealingToolType.entries.size)
  }

  @Test
  fun `crisis detection catches urgent phrases without false positives`() {
    val aiRepo = WarriorAiRepository()
    assertTrue(aiRepo.detectCrisisSignals("I am having suicidal thoughts tonight"))
    assertTrue(aiRepo.detectCrisisSignals("I am afraid for my life right now"))
    assertFalse(aiRepo.detectCrisisSignals("I felt hurt when my boundary was ignored at dinner"))
  }

  @Test
  fun `enum parsers safely default on unknown values`() {
    assertEquals(SubscriptionTier.FREE_WARRIOR, SubscriptionTier.fromRaw("UNKNOWN"))
    assertEquals(JournalCategory.CHECK_IN, JournalCategory.fromRaw(null))
    assertEquals(OhanaBoard.ENCOURAGEMENT, OhanaBoard.fromRaw("INVALID"))
  }

  @Test
  fun `paypal url validator accepts official https domains and rejects unsafe urls`() {
    assertTrue(PayPalUrlValidator.isValidPayPalHttpsUrl("https://www.paypal.com/webapps/billing/plans/subscribe?plan_id=P-123"))
    assertTrue(PayPalUrlValidator.isValidPayPalHttpsUrl("https://paypal.me/redeemedwarrior/19.99"))
    assertTrue(PayPalUrlValidator.isValidPayPalHttpsUrl("https://www.sandbox.paypal.com/checkoutnow?token=ABC"))
    assertFalse(PayPalUrlValidator.isValidPayPalHttpsUrl("http://www.paypal.com/checkoutnow"))
    assertFalse(PayPalUrlValidator.isValidPayPalHttpsUrl("https://evil-paypal.com/phish"))
    assertFalse(PayPalUrlValidator.isValidPayPalHttpsUrl(""))
  }
}
