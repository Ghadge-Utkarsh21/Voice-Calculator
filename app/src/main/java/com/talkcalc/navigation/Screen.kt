package com.talkcalc.navigation

sealed class Screen(val title: String) {
    object Welcome : Screen("Welcome to TalkCalc AI")
    object Calculator : Screen("TalkCalc AI Basic")
    object Scientific : Screen("TalkCalc AI Scientific")
    object History : Screen("Calculation History")
    object Settings : Screen("Settings")
}
