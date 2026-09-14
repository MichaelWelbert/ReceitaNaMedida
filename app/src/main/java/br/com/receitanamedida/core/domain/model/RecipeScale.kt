package br.com.receitanamedida.core.domain.model

class RecipeScale private constructor(
    val factor: Double,
    val source: Source,
) {
    enum class Source {
        Multiplier,
        Yield,
    }

    companion object {
        val AllowedMultipliers = setOf(0.5, 1.0, 1.5, 2.0, 3.0)

        fun multiplier(value: Double): RecipeScale {
            require(value in AllowedMultipliers) { "Unsupported multiplier: $value" }
            return RecipeScale(factor = value, source = Source.Multiplier)
        }

        fun yield(
            original: Double,
            desired: Double,
        ): RecipeScale {
            require(original > 0.0) { "Original yield must be positive." }
            require(desired > 0.0) { "Desired yield must be positive." }
            return RecipeScale(factor = desired / original, source = Source.Yield)
        }
    }
}
