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
        "slate-700-5".toCamelName().shouldBe("slate700_5")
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
            shouldContain("public enum class KnorvicMode {\n    Light,\n    Dark,\n}")
            shouldContain("    manrope: FontFamily,\n")
            shouldContain("    spaceGrotesk: FontFamily,\n")
            shouldContain(
                "    mode: KnorvicMode = " +
                    "if (isSystemInDarkTheme()) KnorvicMode.Dark else KnorvicMode.Light,"
            )
            shouldContain("public class KnorvicColor internal constructor(")
            shouldContain("    public val onPrimary: Color,")
            shouldContain("    public val mapSlate700: Color,")
            shouldContain("public class KnorvicSpace internal constructor(")
            shouldContain("    public val xxs: Dp,")
            shouldContain("private val ColorLightColorPrimary: Color =\n    Color(0xFF1C2B33)")
            shouldContain("private val ColorDarkColorSuccess: Color =\n    Color(0xFF7FC8B4)")
            shouldContain("private val ColorLightColorOnMediaMuted: Color =\n    Color(0x8CFFFFFF)")
            shouldContain("private val ColorLightColorGlass: Color =\n    Color(0x9EFFFFFF)")
            shouldContain("private val SpacingSpaceXxs: Dp =\n    6.dp")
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
            shouldContain("private val DarkKnorvicColor: KnorvicColor = KnorvicColor(")
            shouldContain("private fun defaultKnorvicType(fonts: KnorvicFontFamilies): KnorvicType")
            shouldContain("private val DefaultKnorvicSpace: KnorvicSpace = KnorvicSpace(")
            shouldContain(
                "    val color: KnorvicColor = when (mode) {\n" +
                    "        KnorvicMode.Light -> LightKnorvicColor\n" +
                    "        KnorvicMode.Dark -> DarkKnorvicColor\n" +
                    "    }"
            )
            shouldContain("    val space: KnorvicSpace = DefaultKnorvicSpace\n")
            shouldContain(
                "    val type: KnorvicType = remember(fontFamilies) {\n" +
                    "        defaultKnorvicType(fontFamilies)\n" +
                    "    }"
            )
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
            shouldContain("        val materialColorScheme = remember(mode, color) {")
            shouldContain(
                "            if (mode == KnorvicMode.Dark) {\n                darkColorScheme(\n"
            )
            shouldContain("            } else {\n                lightColorScheme(\n")
            shouldContain("                    primary = color.primary,")
            shouldContain("                    error = color.danger,")
            shouldContain("                displayLarge = type.displayLg,")
            shouldContain("                headlineMedium = type.heading,")
            shouldContain("                small = RoundedCornerShape(radius.sm),")
            shouldContain("                extraLarge = RoundedCornerShape(radius.xl),")
            shouldContain(
                "        MaterialTheme(colorScheme = materialColorScheme, " +
                    "typography = materialTypography, shapes = materialShapes) { content() }"
            )
        }
        code.warnings.any { it.contains("onBackground") }.shouldBe(true)
    }

    @Test
    fun `material 3 tokens named as the slots win over the tokens that look like them 1`() {
        val json =
            """
            {
              "color": {
                "color": { "surface": { "${'$'}type": "color", "${'$'}value": "#FFFFFF" } },
                "material": {
                  "color": {
                    "surface": { "${'$'}type": "color", "${'$'}value": "#F2F6F8" },
                    "primary-fixed": { "${'$'}type": "color", "${'$'}value": "#E9EEF2" }
                  }
                }
              },
              "typography": {
                "type": {
                  "display-lg": {
                    "${'$'}type": "typography",
                    "${'$'}value": { "fontFamily": ["Manrope"], "fontSize": "36" }
                  }
                },
                "material": {
                  "type": {
                    "display-large": {
                      "${'$'}type": "typography",
                      "${'$'}value": { "fontFamily": ["Manrope"], "fontSize": "52" }
                    },
                    "label-large-emphasized": {
                      "${'$'}type": "typography",
                      "${'$'}value": { "fontFamily": ["Manrope"], "fontSize": "14" }
                    }
                  }
                }
              },
              "radius": {
                "radius": { "sm": { "${'$'}type": "borderRadius", "${'$'}value": "6" } },
                "material": {
                  "shape": {
                    "small": { "${'$'}type": "borderRadius", "${'$'}value": "10" },
                    "extra-extra-large": { "${'$'}type": "borderRadius", "${'$'}value": "32" }
                  }
                }
              }
            }
            """
                .trimIndent()
        val code: PenpotGeneratedCode = generate(json, material3 = PenpotMaterial3Config())
        with(code.content) {
            shouldContain("                surface = material.colorSurface,")
            shouldContain("                primaryFixed = material.colorPrimaryFixed,")
            shouldContain("                displayLarge = material.typeDisplayLarge,")
            shouldContain(
                "                labelLargeEmphasized = material.typeLabelLargeEmphasized,"
            )
            shouldContain("                small = RoundedCornerShape(material.shapeSmall),")
            shouldContain(
                "                extraExtraLarge = RoundedCornerShape(material.shapeExtraExtraLarge),"
            )
            shouldNotContain("surface = color.surface")
            shouldNotContain("displayLarge = type.displayLg")
            shouldNotContain("small = RoundedCornerShape(radius.sm)")
        }
    }

    /**
     * Mode (Light, Dark) × Density (Normal, Compact), and a `core` set that every theme enables.
     */
    private fun modeAndDensity(compact: String = ""): String =
        """
        {
          "core": { "radius": { "sm": { "${'$'}type": "borderRadius", "${'$'}value": "4" } } },
          "light": { "color": { "primary": { "${'$'}type": "color", "${'$'}value": "#FFFFFF" } } },
          "dark": { "color": { "primary": { "${'$'}type": "color", "${'$'}value": "#000000" } } },
          "normal": { "space": { "md": { "${'$'}type": "spacing", "${'$'}value": "8" } } },
          "compact": { "space": { "md": { "${'$'}type": "spacing", "${'$'}value": "4" } }$compact },
          "${'$'}themes": [
            { "name": "Light", "group": "Mode", "selectedTokenSets": { "core": "enabled", "light": "enabled" } },
            { "name": "Dark", "group": "Mode", "selectedTokenSets": { "core": "enabled", "dark": "enabled" } },
            { "name": "Normal", "group": "Density", "selectedTokenSets": { "normal": "enabled" } },
            { "name": "Compact", "group": "Density", "selectedTokenSets": { "compact": "enabled" } }
          ],
          "${'$'}metadata": { "tokenSetOrder": ["core", "light", "dark", "normal", "compact"] }
        }
        """
            .trimIndent()

    @Test
    fun `several theme groups 1`() {
        val code: PenpotGeneratedCode =
            generate(modeAndDensity(), material3 = PenpotMaterial3Config())
        with(code.content) {
            shouldContain("public enum class KnorvicMode {\n    Light,\n    Dark,\n}")
            shouldContain("public enum class KnorvicDensity {\n    Normal,\n    Compact,\n}")
            shouldContain(
                "    mode: KnorvicMode = " +
                    "if (isSystemInDarkTheme()) KnorvicMode.Dark else KnorvicMode.Light,\n" +
                    "    density: KnorvicDensity = KnorvicDensity.Normal,\n"
            )
            shouldContain("private val LightKnorvicColor: KnorvicColor = KnorvicColor(")
            shouldContain("private val DarkKnorvicColor: KnorvicColor = KnorvicColor(")
            shouldContain("private val NormalKnorvicSpace: KnorvicSpace = KnorvicSpace(")
            shouldContain(
                "private val CompactKnorvicSpace: KnorvicSpace = KnorvicSpace(\n" +
                    "    md = CompactSpaceMd,\n)"
            )
            shouldContain("private val DefaultKnorvicRadius: KnorvicRadius = KnorvicRadius(")
            shouldNotContain("LightNormalKnorvic")
            shouldContain(
                "    val space: KnorvicSpace = when (density) {\n" +
                    "        KnorvicDensity.Normal -> NormalKnorvicSpace\n" +
                    "        KnorvicDensity.Compact -> CompactKnorvicSpace\n" +
                    "    }"
            )
            shouldContain("        val materialColorScheme = remember(mode, color) {")
            shouldContain("            if (mode == KnorvicMode.Dark) {")
        }
    }

    @Test
    fun `a token that several groups set resolves by penpot set order 1`() {
        val compactColor =
            """, "color": { "primary": { "${'$'}type": "color", "${'$'}value": "#FF0000" } }"""
        val code: PenpotGeneratedCode = generate(modeAndDensity(compact = compactColor))
        with(code.content) {
            shouldContain(
                "private val LightNormalKnorvicColor: KnorvicColor = KnorvicColor(\n" +
                    "    primary = LightColorPrimary,\n)"
            )
            shouldContain(
                "private val DarkCompactKnorvicColor: KnorvicColor = KnorvicColor(\n" +
                    "    primary = CompactColorPrimary,\n)"
            )
            shouldContain(
                "    val color: KnorvicColor = when (mode) {\n" +
                    "        KnorvicMode.Light -> when (density) {\n" +
                    "            KnorvicDensity.Normal -> LightNormalKnorvicColor\n" +
                    "            KnorvicDensity.Compact -> LightCompactKnorvicColor\n" +
                    "        }\n" +
                    "        KnorvicMode.Dark -> when (density) {\n" +
                    "            KnorvicDensity.Normal -> DarkNormalKnorvicColor\n" +
                    "            KnorvicDensity.Compact -> DarkCompactKnorvicColor\n" +
                    "        }\n" +
                    "    }"
            )
        }
    }

    @Test
    fun `a token with another type in another group fails 1`() {
        val compactColor =
            """, "color": { "primary": { "${'$'}type": "spacing", "${'$'}value": "2" } }"""
        shouldThrow<PenpotGenerationException> { generate(modeAndDensity(compact = compactColor)) }
            .message
            .shouldBe(
                "The Penpot token `color.primary` is a `color` in `light` (theme `Light`) and a " +
                    "`spacing` in `compact` (theme `Compact`), which are selected together " +
                    "(`Light` + `Compact`): give both the same type, or different names"
            )
    }

    @Test
    fun `a theme group named as a token group fails 1`() {
        val json = modeAndDensity().replace("\"group\": \"Density\"", "\"group\": \"Space\"")
        shouldThrow<PenpotGenerationException> { generate(json) }
            .message
            .shouldBe(
                "The `space` token class and the `Space` theme enum have the same Kotlin name " +
                    "`KnorvicSpace`: rename one in Penpot"
            )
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
                "The Penpot themes `Dark` have no tokens for color.accent, which other themes have"
            )
    }

    @Test
    fun `a token name that starts with a number fails 1`() {
        val json =
            """
            { "spacing": { "space": { "4": { "${'$'}type": "spacing", "${'$'}value": "16" } } } }
            """
                .trimIndent()
        shouldThrow<PenpotGenerationException> { generate(json) }
            .message
            .shouldBe(
                "The Penpot token `space.4` of `spacing` has a name that starts with a number, " +
                    "`4`: rename it in Penpot, as `space.md` instead of `space.4`"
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
