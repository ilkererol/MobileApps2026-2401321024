package com.example.mypetapp

import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.NoMatchingViewException
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mypetapp.data.database.AppDatabase
import com.example.mypetapp.ui.pets.MainActivity
import junit.framework.AssertionFailedError
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddPetFlowTest {
    @Before
    fun clearDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        AppDatabase.getInstance(context).clearAllTables()
    }

    @Test
    fun addedPetAppearsInList() {
        val scenario = ActivityScenario.launch<MainActivity>(MainActivity::class.java)
        try {
            onView(withId(R.id.add_pet_fab)).perform(click())
            onView(withId(R.id.name_input)).perform(typeText("Rex"), closeSoftKeyboard())
            onView(withId(R.id.save_button)).perform(scrollTo(), click())

            waitUntilDisplayed(allOf<View>(withId(R.id.pet_name), withText("Rex")))
        } finally {
            scenario.close()
        }
    }

    private fun waitUntilDisplayed(matcher: Matcher<View>) {
        val deadline = System.currentTimeMillis() + TIMEOUT_MS
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                onView(matcher).check(matches(isDisplayed()))
                return
            } catch (e: NoMatchingViewException) {
                lastError = e
            } catch (e: AssertionFailedError) {
                lastError = e
            }
            Thread.sleep(POLL_MS)
        }
        throw AssertionError("The view was not displayed in time", lastError)
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
        const val POLL_MS = 100L
    }
}
