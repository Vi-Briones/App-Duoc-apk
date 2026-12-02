package com.example.mastermartini.data

import com.example.mastermartini.R
import com.example.mastermartini.model.Curso
import com.example.mastermartini.model.Leccion

class CursoRepository {
    fun obtenerCursos(): List<Curso> = listOf(
        Curso(
            id = "cur_1",
            titulo = "Dominio de Coberturas y Templado",
            instructor = "Chef Carlos Mendoza",
            nivel = "Básico",
            descripcion = "Aprende a manejar temperaturas y lograr brillo profesional en bombones y tortas.",
            imagenRes = R.drawable.chocolateria,
            lecciones = listOf(
                Leccion(
                    id = "lec_1_1",
                    orden = 1,
                    titulo = "Tipos de cobertura y usos",
                    duracion = "8 min",
                    resumen = """
                        Conocer qué cobertura elegir ahorra tiempo y evita pérdidas en tu cocina.

                        1. Cobertura sucedánea (con grasa vegetal):
                        Es ideal para baños rápidos, decoración, alfajores y figuras. No necesita templado estricto: solo debes derretirla suavemente y aplicarla.

                        2. Chocolate real (con manteca de cacao):
                        Ofrece un sabor más intenso y se funde mejor en boca. Requiere controlar la temperatura (templado) para que quede brillante y firme a temperatura ambiente.

                        Consejo práctico:
                        Guarda siempre tus coberturas en un lugar fresco y seco (entre 18 °C y 20 °C), lejos de olores fuertes y nunca en el refrigerador sin bolsa hermética.
                    """.trimIndent()
                ),
                Leccion(
                    id = "lec_1_2",
                    orden = 2,
                    titulo = "Control de temperatura paso a paso",
                    duracion = "12 min",
                    resumen = """
                        El error más común al trabajar con chocolate es pasarse de calor y quemarlo. Sigue esta guía segura:

                        1. Derrite a baño María suave o en microondas:
                        Si usas microondas, calienta en intervalos cortos de 30 segundos y revuelve siempre entre cada pausa.

                        2. Cuida el agua y el vapor:
                        Una sola gota de agua puede endurecer y cortar toda la mezcla. Seca bien tus espátulas y recipientes antes de empezar.

                        3. Temperaturas de referencia:
                        • Chocolate negro: fundir hasta 45 °C y trabajar cerca de 31 °C.
                        • Chocolate con leche o blanco: fundir máximo a 40 °C y trabajar entre 28 °C y 29 °C.

                        Consejo práctico:
                        Si no tienes termómetro, prueba una gota en el dorso de la mano: debe sentirse tibia, nunca caliente.
                    """.trimIndent()
                ),
                Leccion(
                    id = "lec_1_3",
                    orden = 3,
                    titulo = "Baño espejo y decoración",
                    duracion = "10 min",
                    resumen = """
                        Un buen acabado hace que tus tortas llamen la atención apenas el cliente mira la vitrina.

                        1. Prepara la base bien fría:
                        Antes de bañar una torta, déjala al menos 2 horas en frío. Así el baño se adhiere parejo y no se escurre de más.

                        2. Aplica en un solo movimiento:
                        Vierte el baño desde el centro hacia los bordes en forma circular. Evita repasar con la espátula cuando ya empezó a secar.

                        3. Limpieza del borde inferior:
                        Cuando deje de gotear, pasa una espátula limpia por la base antes de trasladar la torta a su bandeja final.

                        Consejo práctico:
                        Reutiliza el excedente que cae sobre la rejilla filtrándolo con un colador fino antes de volver a fundirlo.
                    """.trimIndent()
                )
            )
        ),
        Curso(
            id = "cur_2",
            titulo = "Pastelería de Vitrina Rentable",
            instructor = "Chef Andrea Silva",
            nivel = "Intermedio",
            descripcion = "Optimiza rendimientos de crema y conservación para aumentar tus ventas diarias.",
            imagenRes = R.drawable.crema,
            lecciones = listOf(
                Leccion(
                    id = "lec_2_1",
                    orden = 1,
                    titulo = "Rendimiento y batido óptimo",
                    duracion = "9 min",
                    resumen = """
                        Batir correctamente la crema vegetal permite obtener mayor volumen y una textura firme que dura todo el día.

                        1. Enfría la crema antes de batir:
                        Mantén el envase refrigerado entre 4 °C y 8 °C por al menos 12 horas antes de usarlo. Nunca la congeles antes de batir.

                        2. Velocidad media constante:
                        Comienza a velocidad media para incorporar aire de forma pareja. Batir al máximo desde el inicio genera burbujas grandes y hace que la crema se baje más rápido.

                        3. Punto exacto de batido:
                        Detén la batidora cuando se formen picos firmes y lisos. Si te pasas de batido, la crema se verá porosa y difícil de alisar.

                        Consejo práctico:
                        Si la crema quedó un poco sobrebatida, agrega un chorrito pequeño de crema líquida fría y mezcla suavemente a mano para recuperar la suavidad.
                    """.trimIndent()
                ),
                Leccion(
                    id = "lec_2_2",
                    orden = 2,
                    titulo = "Conservación en frío sin grietas",
                    duracion = "11 min",
                    resumen = """
                        Mantener tus tortas frescas y sin grietas durante 72 horas te ayuda a reducir mermas y vender mejor.

                        1. Protege del aire directo:
                        El frío seco del refrigerador reseca la crema y la agrieta. Guarda las tortas en cajas cerradas o vitrinas con humedad controlada.

                        2. Hidrata bien el bizcocho:
                        Un bizcocho seco absorbe la humedad de la crema y hace que se parta la cobertura. Aplica almíbar de forma pareja en cada capa.

                        3. Orden de rotación en vitrina:
                        Etiqueta siempre la fecha de elaboración en la base y vende primero lo más antiguo para asegurar frescura constante.

                        Consejo práctico:
                        Saca las tortas de la vitrina solo al momento de entregarlas para evitar cambios bruscos de temperatura que generen condensación.
                    """.trimIndent()
                )
            )
        )
    )

    fun obtenerPorId(id: String): Curso? = obtenerCursos().find { it.id == id }
}