package com.rootlocalghost.finflow

import com.rootlocalghost.finflow.domain.ai.RichVisualParser
import com.rootlocalghost.finflow.domain.model.RichAiVisual
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RichVisualParserTest {

    @Test
    fun parsesFinFlowVisualFlowchartJson() {
        val raw = """
            {
              "type": "flowchart",
              "title": "Salary Split",
              "steps": [
                {"title": "Income", "badge": "৳10k"},
                {"title": "Bills", "subtitle": "Rent & Wi-Fi", "badge": "৳5k"},
                {"title": "Savings", "badge": "৳2k"}
              ]
            }
        """.trimIndent()
        val parsed = RichVisualParser.parseFromCodeBlock("finflow-visual", raw)
        assertTrue(parsed is RichAiVisual.Flowchart)
        val flow = parsed as RichAiVisual.Flowchart
        assertEquals("Salary Split", flow.title)
        assertEquals(3, flow.steps.size)
        assertEquals("৳5k", flow.steps[1].badge)
    }

    @Test
    fun parsesMermaidFlowchartIntoNativeFlowchart() {
        val mermaid = """
            flowchart TD
            A["Monthly Income"] --> B["Fixed Bills"]
            B --> C["Emergency Fund"]
        """.trimIndent()
        val parsed = RichVisualParser.parseFromCodeBlock("mermaid", mermaid)
        assertTrue(parsed is RichAiVisual.Flowchart)
        val flow = parsed as RichAiVisual.Flowchart
        assertEquals(3, flow.steps.size)
        assertEquals("Monthly Income", flow.steps[0].title)
        assertEquals("Emergency Fund", flow.steps[2].title)
    }

    @Test
    fun returnsNullOnMalformedJsonWithoutCrashing() {
        assertNull(RichVisualParser.parseFromCodeBlock("finflow-visual", "{broken json"))
        assertNull(RichVisualParser.parseFromCodeBlock("kotlin", "val x = 1"))
    }
}
