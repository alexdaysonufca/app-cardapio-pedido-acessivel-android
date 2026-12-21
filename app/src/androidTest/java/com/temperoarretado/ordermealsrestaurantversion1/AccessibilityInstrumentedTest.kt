package com.temperoarretado.ordermealsrestaurantversion1

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.accessibility.AccessibilityChecks
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccessibilityInstrumentedTest {

    @Test
    fun loginScreenPassesAutomatedAccessibilityChecks() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.button_Login)).check(matches(isDisplayed()))
            onView(withId(R.id.btn_cover_audio_description)).check(matches(isDisplayed()))
            onView(withId(R.id.button_Login)).perform(click())
        }
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun enableAccessibilityChecks() {
            AccessibilityChecks.enable().setRunChecksFromRootView(true)
        }
    }
}
