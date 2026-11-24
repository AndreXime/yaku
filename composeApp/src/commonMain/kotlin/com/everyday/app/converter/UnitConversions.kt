package com.everyday.app.converter

fun celsiusToFahrenheit(celsius: Double): Double = celsius * 9.0 / 5.0 + 32.0

fun fahrenheitToCelsius(fahrenheit: Double): Double = (fahrenheit - 32.0) * 5.0 / 9.0

fun kilometersToMiles(km: Double): Double = km * 0.621371

fun milesToKilometers(miles: Double): Double = miles / 0.621371
