import me.kroppeb.aoc.helpers.graph.GNode
import me.kroppeb.aoc.helpers.graph.buildGraph
import kotlin.test.Test
import kotlin.test.assertEquals

class GraphTest {
	@Test
	fun `builder nodes are usable after build`() {
		lateinit var one: GNode<Int>
		buildGraph {
			one = node(1)
			1 con 2
		}
		assertEquals(listOf(2), one.ns.map { it.value })
	}
}
