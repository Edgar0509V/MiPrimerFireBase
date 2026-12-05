package com.example.miprimerfirebase.model.service.module

import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.perf.metrics.Trace

inline fun <T> trace(name: String, block: Trace.() -> T): T {
    val trace = FirebasePerformance.getInstance().newTrace(name)
    trace.start()
    return try {
        trace.block()
    } finally {
        trace.stop()
    }
}
