package me.bossm0n5t3r.koog

@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ExampleInfo(
    val title: String,
)

interface Example {
    suspend fun run()
}
