package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

/** A design token of a Penpot token set, as Penpot exports it in DTCG JSON. */
internal data class PenpotToken(
    val set: String,
    val name: String,
    val type: String,
    val value: JsonElement,
)

/**
 * A Penpot theme: the token sets it enables, in the order Penpot resolves them, and the sets it
 * only reads references from (`source`).
 */
internal data class PenpotTheme(
    val name: String,
    val group: String,
    val sets: List<String>,
    val sourceSets: List<String> = emptyList(),
)

/** The tokens of a Penpot file: its sets in Penpot's order, and its themes. */
internal data class PenpotTokens(
    val sets: Map<String, List<PenpotToken>>,
    val themes: List<PenpotTheme>,
) {

    internal companion object {

        private const val Value = "\$value"
        private const val Type = "\$type"
        private const val Themes = "\$themes"
        private const val Metadata = "\$metadata"
        private const val TokenSetOrder = "tokenSetOrder"
        private const val SelectedTokenSets = "selectedTokenSets"

        internal fun parse(json: String): PenpotTokens {
            val root: JsonObject = Json.parseToJsonElement(json).asObject("the tokens file")
            val setNames: List<String> = root.keys.filterNot { it.startsWith("$") }
            val order: List<String> =
                root[Metadata]
                    ?.asObject(Metadata)
                    ?.get(TokenSetOrder)
                    ?.asArray("$Metadata.$TokenSetOrder")
                    ?.map { it.jsonPrimitive.content }
                    .orEmpty()
            val orderedSetNames: List<String> =
                order.filter { it in setNames } + setNames.filterNot { it in order }

            val sets: Map<String, List<PenpotToken>> = orderedSetNames.associateWith { set ->
                collectTokens(set = set, path = emptyList(), node = root.getValue(set))
            }

            val themes: List<PenpotTheme> =
                root[Themes]?.asArray(Themes).orEmpty().map { element ->
                    val theme: JsonObject = element.asObject("a theme of $Themes")
                    val name: String = theme.string("name") ?: error("A Penpot theme has no name")
                    val selected: Map<String, String?> =
                        theme[SelectedTokenSets]
                            ?.asObject("$SelectedTokenSets of $name")
                            ?.mapValues { it.value.jsonPrimitive.contentOrNull }
                            .orEmpty()
                    PenpotTheme(
                        name = name,
                        group = theme.string("group").orEmpty(),
                        sets = orderedSetNames.filter { selected[it] == "enabled" },
                        sourceSets = orderedSetNames.filter { selected[it] == "source" },
                    )
                }

            return PenpotTokens(sets = sets, themes = themes)
        }

        private fun collectTokens(
            set: String,
            path: List<String>,
            node: JsonElement,
        ): List<PenpotToken> {
            val obj: JsonObject = node.asObject("${path.joinToString(".")} in $set")
            val value: JsonElement? = obj[Value]
            if (value != null) {
                val name: String = path.joinToString(".")
                val type: String =
                    obj.string(Type) ?: error("The Penpot token `$name` of `$set` has no $Type")
                return listOf(PenpotToken(set = set, name = name, type = type, value = value))
            }
            return obj.entries
                .filterNot { (key, _) -> key.startsWith("$") }
                .flatMap { (key, child) -> collectTokens(set, path + key, child) }
        }

        /**
         * The committed form of the tokens: Penpot's DTCG JSON with every object key sorted and
         * indented with two spaces. The active themes and sets are dropped, since they only say
         * what the last Penpot user was looking at, and changing them changes no token.
         */
        @OptIn(ExperimentalSerializationApi::class)
        internal fun normalize(json: String): String {
            val root: JsonObject = Json.parseToJsonElement(json).asObject("the tokens file")
            val withoutActive: JsonObject =
                JsonObject(
                    root.mapValues { (key, value) ->
                        if (key != Metadata) value
                        else
                            JsonObject(
                                value.asObject(Metadata).filterKeys {
                                    it != "activeThemes" && it != "activeSets"
                                }
                            )
                    }
                )
            val printer = Json {
                prettyPrint = true
                prettyPrintIndent = "  "
            }
            return printer.encodeToString(JsonElement.serializer(), withoutActive.sorted()) + "\n"
        }

        private fun JsonElement.sorted(): JsonElement =
            when (this) {
                is JsonObject ->
                    JsonObject(
                        entries.sortedBy { it.key }.associate { it.key to it.value.sorted() }
                    )
                is JsonArray -> JsonArray(map { it.sorted() })
                is JsonPrimitive -> this
            }
    }
}

internal fun JsonElement.asObject(what: String): JsonObject =
    this as? JsonObject ?: error("Expected a JSON object for $what, found: $this")

internal fun JsonElement.asArray(what: String): JsonArray =
    this as? JsonArray ?: error("Expected a JSON array for $what, found: $this")

internal fun JsonObject.string(key: String): String? = (get(key) as? JsonPrimitive)?.contentOrNull
