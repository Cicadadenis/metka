package com.example.arqr

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.math.Vector3
import com.google.ar.sceneform.rendering.Color
import com.google.ar.sceneform.rendering.MaterialFactory
import com.google.ar.sceneform.rendering.ShapeFactory
import com.google.ar.sceneform.ux.ArFragment

class ARActivity : AppCompatActivity() {

    private lateinit var arFragment: ArFragment

    // Флаг: маркер уже размещён — не дублировать
    private var markerPlaced = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar)

        val markerData = intent.getStringExtra("marker_data") ?: "ARPoint"

        arFragment = supportFragmentManager.findFragmentById(R.id.arFragment) as ArFragment

        // Геосpatial API убран. Маркер ставится тапом по обнаруженной плоскости
        arFragment.setOnTapArPlaneListener { hitResult: HitResult, _: Plane, _ ->
            if (!markerPlaced) {
                placeMarker(hitResult)
                markerPlaced = true
                Toast.makeText(this, "Точка: $markerData", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun placeMarker(hitResult: HitResult) {
        MaterialFactory.makeOpaqueWithColor(this, Color(android.graphics.Color.RED))
            .thenAccept { material ->
                val sphere = ShapeFactory.makeSphere(0.1f, Vector3.zero(), material)
                val anchor = hitResult.createAnchor()
                val node = AnchorNode(anchor)
                node.renderable = sphere
                node.setParent(arFragment.arSceneView.scene)
            }
    }
}
