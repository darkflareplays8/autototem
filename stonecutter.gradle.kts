plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.2" /* [SC] DO NOT EDIT */

tasks.register("publishModrinth") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("modrinth").map { it.values.toList() })
}

stonecutter tasks {
    order("modrinth")
}
