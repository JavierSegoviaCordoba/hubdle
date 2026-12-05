package hubdle.platform

import java.util.Optional
import org.gradle.api.xdl.ConfigurationNode
import org.gradle.api.xdl.NodeMapper
import org.gradle.api.xdl.ReactionScope

fun xdlNode(vararg fields: Pair<String, Any?>): ConfigurationNode = XdlNode(mapOf(*fields))

fun featureNode(vararg fields: Pair<String, Any?>): ConfigurationNode =
    xdlNode("enabled" to true, "loggingEnabled" to false, *fields)

fun xdlBranch(name: String, vararg fields: Pair<String, Any?>): Any =
    XdlBranch(name, mapOf(*fields))

fun xdlBranchNode(name: String, vararg fields: Pair<String, Any?>): ConfigurationNode =
    XdlNode(xdlBranch(name, *fields))

fun reactionScope(vararg ancestors: Any): ReactionScope = XdlReactionScope(ancestors.toList())

private class XdlNode(private val value: Any?) : ConfigurationNode {

    override fun field(name: String): ConfigurationNode =
        findField(name).orElseThrow { NoSuchElementException("No field '$name'") }

    override fun findField(name: String): Optional<ConfigurationNode> {
        val fields: Map<*, *> = if (value is XdlBranch) value.fields else value as Map<*, *>
        return if (fields.containsKey(name)) Optional.of(XdlNode(fields[name]))
        else Optional.empty()
    }

    override fun asInt(): Int = value as Int

    override fun asBool(): Boolean = value as Boolean

    override fun asString(): String = value as String

    override fun asFloat(): Double = value as Double

    override fun <T : Any> asList(mapper: NodeMapper<T>): List<T> =
        (value as List<*>).map { item: Any? -> mapper.map(XdlNode(item)) }

    override fun <K : Any, V : Any> asMap(
        keyMapper: NodeMapper<K>,
        valueMapper: NodeMapper<V>,
    ): Map<K, V> =
        (value as Map<*, *>).entries.associate { (key: Any?, item: Any?) ->
            keyMapper.map(XdlNode(key)) to valueMapper.map(XdlNode(item))
        }

    override fun resolvedBranch(): String =
        when (value) {
            is XdlBranch -> value.name
            is Boolean -> "Bool"
            is String -> "String"
            else -> error("No branch for '$value'")
        }
}

private class XdlBranch(val name: String, val fields: Map<String, Any?>)

private class XdlReactionScope(private val ancestors: List<Any>) : ReactionScope {

    override fun <A : Any> ancestor(type: Class<A>): Optional<A> =
        Optional.ofNullable(ancestors.firstOrNull(type::isInstance)?.let(type::cast))

    override fun ancestors(): List<*> = ancestors
}
