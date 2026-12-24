package com.internship.quotesapp

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.internship.quotesapp.ui.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuotesUiTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun nextPreviousRandomButtonsWork() {
        onView(withId(R.id.tvQuoteIndex)).check(matches(withText("1 / 30")))
        onView(withId(R.id.btnNext)).perform(click())
        onView(withId(R.id.tvQuoteIndex)).check(matches(withText("2 / 30")))
        onView(withId(R.id.btnPrevious)).perform(click())
        onView(withId(R.id.tvQuoteIndex)).check(matches(withText("1 / 30")))
        onView(withId(R.id.btnRandom)).perform(click())
        onView(withId(R.id.tvQuoteText)).check(matches(isDisplayed()))
    }
}
