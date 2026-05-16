package com.example.raithabharosahub.utils

object DataGenerator {
    // Generates a random moisture level between 10% and 40% as requested
    fun generateMoistureLevel(): Int {
        return (10..40).random()
    }

    // Evaluates if soil is too wet to sow
    fun evaluateMoisture(moisture: Int): Pair<Int, String> {
        return if (moisture > 20) {
            Pair(40, "Wait: Soil too wet to sow") // Red indicator logic
        } else {
            Pair(95, "Go: Optimal Sowing Window!") // Green indicator logic
        }
    }
}