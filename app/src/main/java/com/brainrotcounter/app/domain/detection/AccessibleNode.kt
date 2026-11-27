package com.brainrotcounter.app.domain.detection

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

data class NodeBounds(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0
) {
    val width: Int get() = (right - left).coerceAtLeast(0)
    val height: Int get() = (bottom - top).coerceAtLeast(0)
}

/**
 * Abstraction over accessibility node for 100% pure JVM unit testability.
 */
interface AccessibleNode {
    val className: String?
    val viewIdResourceName: String?
    val isScrollable: Boolean
    val isVisibleToUser: Boolean
    val boundsInScreen: NodeBounds
    val childCount: Int

    fun getChild(index: Int): AccessibleNode?
    fun recycle()
}

/**
 * Real Android wrapper around AccessibilityNodeInfo.
 * Strictly respects privacy constraints (no text, no contentDescription access).
 */
class AndroidAccessibleNode(private val node: AccessibilityNodeInfo) : AccessibleNode {

    override val className: String?
        get() = node.className?.toString()

    override val viewIdResourceName: String?
        get() = node.viewIdResourceName

    override val isScrollable: Boolean
        get() = node.isScrollable

    override val isVisibleToUser: Boolean
        get() = node.isVisibleToUser

    override val boundsInScreen: NodeBounds
        get() {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            return NodeBounds(rect.left, rect.top, rect.right, rect.bottom)
        }

    override val childCount: Int
        get() = node.childCount

    override fun getChild(index: Int): AccessibleNode? {
        val child = node.getChild(index) ?: return null
        return AndroidAccessibleNode(child)
    }

    override fun recycle() {
        try {
            @Suppress("DEPRECATION")
            node.recycle()
        } catch (_: Throwable) {
            // Safe ignore on modern Android
        }
    }
}

/**
 * Fake AccessibleNode for fast, zero-dependency unit tests.
 */
class FakeAccessibleNode(
    override val className: String? = "androidx.viewpager2.widget.ViewPager2",
    override val viewIdResourceName: String? = null,
    override val isScrollable: Boolean = true,
    override val isVisibleToUser: Boolean = true,
    override val boundsInScreen: NodeBounds = NodeBounds(0, 0, 1080, 2400),
    private val children: List<AccessibleNode> = emptyList()
) : AccessibleNode {

    override val childCount: Int
        get() = children.size

    override fun getChild(index: Int): AccessibleNode? {
        return children.getOrNull(index)
    }

    override fun recycle() {
        // No-op for fake node
    }
}

