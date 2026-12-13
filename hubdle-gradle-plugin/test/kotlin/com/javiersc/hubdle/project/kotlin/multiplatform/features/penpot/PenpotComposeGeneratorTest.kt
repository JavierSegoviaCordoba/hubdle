package com.javiersc.hubdle.project.kotlin.multiplatform.features.penpot

import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotComposeGenerator
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGeneratedCode
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGenerationException
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotGeneratorConfig
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotMaterial3Config
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.PenpotTokens
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.parseColorOrNull
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.toCamelName
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal.toPascalName
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class PenpotComposeGeneratorTest {

    private val knorvic: String =
        checkNotNull(this::class.java.getResource("/penpot/tokens.json")).readText()

    private fun generate(
        json: String,
        material3: PenpotMaterial3Config? = null,
        visibility: String = "private",
    ): PenpotGeneratedCode =
        PenpotComposeGenerator(
                tokens = PenpotTokens.parse(json),
                config =
                    PenpotGeneratorConfig(
                        packageName = "com.knorvic.design",
                        name = "Knorvic",
                        tokenVisibility = visibility,
                        material3 = material3,
                    ),
            )
            .generate()

    @Test
    fun `names 1`() {
        "on-primary".toCamelName().shouldBe("onPrimary")
        "map.slate-700".toCamelName().shouldBe("mapSlate700")
        "1-5".toCamelName().shouldBe("_1_5")
        "2xl".toCamelName().shouldBe("_2xl")
        "size.2xl".toCamelName().shouldBe("size2xl")
        "object".toCamelName().shouldBe("`object`")
        "color/light".toPascalName().shouldBe("ColorLight")
        "Space Grotesk".toCamelName().shouldBe("spaceGrotesk")
    }

    @Test
    fun `colors 1`() {
        parseColorOrNull("#1C2B33").shouldBe(0xFF1C2B33)
        parseColorOrNull("#ffffff8c").shouldBe(0x8CFFFFFF)
        parseColorOrNull("#fff").shouldBe(0xFFFFFFFF)
        parseColorOrNull("rgba(255, 255, 255, 0.62)").shouldBe(0x9EFFFFFF)
        parseColorOrNull("rgb(0, 68, 102)").shouldBe(0xFF004466)
        parseColorOrNull("blue").shouldBe(null)
    }

    @Test
    fun `normalize sorts the keys and drops the active themes 1`() {
        val json =
            """{"b":{"x":{"${'$'}value":"#FFF","${'$'}type":"color"}},"a":{},""" +
                """"${'$'}metadata":{"tokenSetOrder":["b","a"],"activeThemes":["Mode/Light"],""" +
                """"activeSets":["b"]}}"""
        val normalized: String = PenpotTokens.normalize(json)
        normalized.shouldBe(
            """
            |{
            |  "${'$'}metadata": {
            |    "tokenSetOrder": [
            |      "b",
            |      "a"
            |    ]
            |  },
            |  "a": {},
            |  "b": {
            |    "x": {
            |      "${'$'}type": "color",
            |      "${'$'}value": "#FFF"
            |    }
            |  }
            |}
            |"""
                .trimMargin()
        )
        PenpotTokens.normalize(normalized).shouldBe(normalized)
    }

    @Test
    fun `parse keeps penpot set order and themes 1`() {
        val tokens: PenpotTokens = PenpotTokens.parse(knorvic)
        tokens.sets.keys
            .toList()
            .shouldBe(
                listOf("color/light", "color/dark", "spacing", "radius", "typography", "shadow")
            )
        tokens.themes
            .map { it.name to it.sets }
            .shouldBe(
                listOf(
                    "Light" to listOf("color/light", "spacing", "radius", "typography", "shadow"),
                    "Dark" to listOf("color/dark", "spacing", "radius", "typography", "shadow"),
                )
            )
    }

    @Test
    fun `knorvic design system 1`() {
        val code: PenpotGeneratedCode = generate(knorvic)
        File("build/penpot/KnorvicTheme.kt").apply {
            parentFile.mkdirs()
            writeText(code.content)
        }
        code.fileName.shouldBe("KnorvicTheme.kt")
        with(code.content) {
            shouldContain("package com.knorvic.design")
            shouldContain("public object KnorvicTheme {")
            shouldContain("    public val color: KnorvicColor\n")
            shouldContain("public enum class KnorvicThemeVariant {\n    Light,\n    Dark,\n}")
            shouldContain("    manrope: FontFamily,\n")
            shouldContain("    spaceGrotesk: FontFamily,\n")
            shouldContain(
                "    variant: KnorvicThemeVariant = " +
                    "if (isSystemInDarkTheme()) KnorvicThemeVariant.Dark else KnorvicThemeVariant.Light,"
            )
            shouldContain("public class KnorvicColor internal constructor(")
            shouldContain("    public val onPrimary: Color,")
            shouldContain("    public val mapSlate700: Color,")
            shouldContain("public class KnorvicSpace internal constructor(")
            shouldContain("    public val _1_5: Dp,")
            shouldContain("private val ColorLightColorPrimary: Color =\n    Color(0xFF1C2B33)")
            shouldContain("private val ColorDarkColorSuccess: Color =\n    Color(0xFF7FC8B4)")
            shouldContain("private val ColorLightColorOnMediaMuted: Color =\n    Color(0x8CFFFFFF)")
            shouldContain("private val ColorLightColorGlass: Color =\n    Color(0x9EFFFFFF)")
            shouldContain("private val SpacingSpace1_5: Dp =\n    6.dp")
            shouldContain("private val RadiusRadiusFull: Dp =\n    999.dp")
            shouldContain(
                "private fun typographyTypeBody(fonts: KnorvicFontFamilies): TextStyle =\n" +
                    "    TextStyle(fontFamily = fonts.manrope, fontSize = 14.sp, " +
                    "fontWeight = FontWeight(500), lineHeight = 1.2.em)"
            )
            shouldContain(
                "private val ShadowShadowSm: Shadow =\n    Shadow(radius = 3.dp, " +
                    "color = Color(0x14000000), spread = 0.dp, offset = DpOffset(x = 0.dp, y = 1.dp))"
            )
            shouldContain("    familyDisplay = fonts.spaceGrotesk,")
            shouldContain("private val LightKnorvicColor: KnorvicColor = KnorvicColor(")
            shouldContain("private fun lightKnorvicType(fonts: KnorvicFontFamilies): KnorvicType")
            shouldContain("        content()")
            shouldNotContain("MaterialTheme")
        }
        code.warnings.shouldBe(emptyList())
    }

    @Test
    fun `token visibility 1`() {
        val code: PenpotGeneratedCode = generate(knorvic, visibility = "internal")
        code.content.shouldContain("internal val ColorLightColorPrimary: Color =")
        code.content.shouldContain("internal class KnorvicFontFamilies(")
    }

    @Test
    fun `material 3 1`() {
        val material3 =
            PenpotMaterial3Config(
                colors = mapOf("color.danger" to "error"),
                typography = mapOf("type.heading" to "headlineMedium"),
            )
        val code: PenpotGeneratedCode = generate(knorvic, material3 = material3)
        with(code.content) {
            shouldContain("import androidx.compose.material3.MaterialTheme")
            shouldContain(
                "                KnorvicThemeVariant.Dark ->\n                    darkColorScheme("
            )
            shouldContain("                        primary = color.primary,")
            shouldContain("                        error = color.danger,")
            shouldContain("                displayLarge = type.displayLg,")
            shouldContain("                headlineMedium = type.heading,")
            shouldContain("                small = RoundedCornerShape(radius.sm),")
            shouldContain("                extraLarge = RoundedCornerShape(radius.xl),")
            shouldContain(
                "        MaterialTheme(colorScheme = colorScheme, typography = typography, " +
                    "shapes = shapes) { content() }"
            )
        }
        code.warnings.any { it.contains("onBackground") }.shouldBe(true)
    }

    @Test
    fun `references 1`() {
        val json =
            """
            {
              "core": {
                "brand": { "${'$'}type": "color", "${'$'}value": "#004466" },
                "gap": { "${'$'}type": "spacing", "${'$'}value": "8" },
                "size": { "${'$'}type": "fontSizes", "${'$'}value": "14" },
                "family": { "${'$'}type": "fontFamilies", "${'$'}value": ["Manrope"] }
              },
              "light": {
                "color": {
                  "primary": { "${'$'}type": "color", "${'$'}value": "{brand}" },
                  "strong": { "${'$'}type": "color", "${'$'}value": "{color.primary}" }
                },
                "space": { "md": { "${'$'}type": "spacing", "${'$'}value": "{gap}" } },
                "type": {
                  "body": {
                    "${'$'}type": "typography",
                    "${'$'}value": { "fontFamilies": "{family}", "fontSizes": "{size}" }
                  }
                }
              },
              "${'$'}themes": [
                { "name": "Light", "group": "", "selectedTokenSets": { "core": "source", "light": "enabled" } }
              ]
            }
            """
                .trimIndent()
        val code: PenpotGeneratedCode = generate(json)
        with(code.content) {
            shouldContain("private val LightColorPrimary: Color =\n    CoreBrand")
            shouldContain("private val LightColorStrong: Color =\n    LightColorPrimary")
            shouldContain("private val CoreBrand: Color =\n    Color(0xFF004466)")
            shouldContain("private val LightSpaceMd: Dp =\n    CoreGap")
            shouldContain(
                "private fun lightTypeBody(fonts: KnorvicFontFamilies): TextStyle =\n" +
                    "    TextStyle(fontFamily = fonts.manrope, fontSize = CoreSize)"
            )
            shouldContain("    variant: KnorvicThemeVariant = KnorvicThemeVariant.Light,")
        }
    }

    @Test
    fun `several shadow layers fail 1`() {
        val json =
            """
            {
              "shadow": {
                "shadow": {
                  "md": {
                    "${'$'}type": "shadow",
                    "${'$'}value": [
                      { "offsetX": "0", "offsetY": "1", "blur": "2", "spread": "0", "color": "#000000", "inset": false },
                      { "offsetX": "0", "offsetY": "4", "blur": "8", "spread": "0", "color": "#000000", "inset": false }
                    ]
                  }
                }
              }
            }
            """
                .trimIndent()
        shouldThrow<PenpotGenerationException> { generate(json) }
            .message
            .shouldBe(
                "The Penpot shadow `shadow.md` has 2 layers, and a Compose `Shadow` is a single " +
                    "one: use one token per shadow"
            )
    }

    @Test
    fun `missing token in a theme fails 1`() {
        val json =
            """
            {
              "light": { "color": { "primary": { "${'$'}type": "color", "${'$'}value": "#FFF" },
                                    "accent": { "${'$'}type": "color", "${'$'}value": "#000" } } },
              "dark": { "color": { "primary": { "${'$'}type": "color", "${'$'}value": "#000" } } },
              "${'$'}themes": [
                { "name": "Light", "group": "Mode", "selectedTokenSets": { "light": "enabled" } },
                { "name": "Dark", "group": "Mode", "selectedTokenSets": { "dark": "enabled" } }
              ]
            }
            """
                .trimIndent()
        shouldThrow<PenpotGenerationException> { generate(json) }
            .message
            .shouldBe(
                "The Penpot theme `Dark` has no tokens for color.accent, which other themes have"
            )
    }

    @Test
    fun `expressions fail and unsupported types are skipped 1`() {
        val expression =
            """
            { "s": { "space": {
              "md": { "${'$'}type": "spacing", "${'$'}value": "8" },
              "lg": { "${'$'}type": "spacing", "${'$'}value": "{space.md} * 2" } } } }
            """
                .trimIndent()
        shouldThrow<PenpotGenerationException> { generate(expression) }
            .message
            .shouldBe(
                "The Penpot token `space.lg` of `s` has the expression `{space.md} * 2`, and " +
                    "only plain references, as `{color.primary}`, are supported"
            )

        val textCase =
            """
            { "s": { "space": { "md": { "${'$'}type": "spacing", "${'$'}value": "8" } },
                     "case": { "upper": { "${'$'}type": "textCase", "${'$'}value": "uppercase" } } } }
            """
                .trimIndent()
        generate(textCase)
            .warnings
            .shouldContain(
                "The Penpot token `case.upper` is skipped: Compose has no type for `textCase` tokens"
            )
    }
}
