package com.example.mastermartini.data

import com.example.mastermartini.R
import com.example.mastermartini.model.Curso
import com.example.mastermartini.model.Leccion
import com.example.mastermartini.model.Pregunta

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
                    recetaId = "rec_1",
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
                    """.trimIndent(),
                    preguntas = listOf(
                        Pregunta(
                            texto = "¿Qué cobertura NO necesita templado estricto?",
                            opciones = listOf("Chocolate real", "Cobertura sucedánea", "Ninguna de las dos"),
                            correcta = 1,
                            explicacion = "La cobertura sucedánea usa grasa vegetal: basta con derretirla suavemente."
                        ),
                        Pregunta(
                            texto = "¿Dónde conviene guardar las coberturas?",
                            opciones = listOf("En el refrigerador sin bolsa", "Junto al horno", "En un lugar fresco y seco, entre 18 °C y 20 °C"),
                            correcta = 2,
                            explicacion = "Lejos del calor y de olores fuertes se conservan mejor."
                        )
                    )
                ),
                Leccion(
                    id = "lec_1_2",
                    orden = 2,
                    recetaId = "rec_1",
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
                    """.trimIndent(),
                    preguntas = listOf(
                        Pregunta(
                            texto = "Si derrites chocolate en el microondas, ¿cómo debes hacerlo?",
                            opciones = listOf("En intervalos de 30 segundos, revolviendo entre cada uno", "5 minutos seguidos a máxima potencia", "Con un poco de agua para que no se queme"),
                            correcta = 0,
                            explicacion = "Los intervalos cortos evitan que el chocolate se queme."
                        ),
                        Pregunta(
                            texto = "¿Qué pasa si cae una gota de agua en el chocolate derretido?",
                            opciones = listOf("Queda más brillante", "Se endurece y se corta la mezcla", "No pasa nada"),
                            correcta = 1,
                            explicacion = "Por eso hay que secar bien espátulas y recipientes antes de empezar."
                        )
                    )
                ),
                Leccion(
                    id = "lec_1_3",
                    orden = 3,
                    recetaId = "rec_1",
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
                    """.trimIndent(),
                    preguntas = listOf(
                        Pregunta(
                            texto = "¿Cuánto tiempo en frío necesita la torta antes de bañarla?",
                            opciones = listOf("10 minutos", "Al menos 2 horas", "No necesita frío"),
                            correcta = 1,
                            explicacion = "Con la base bien fría el baño se adhiere parejo y no se escurre."
                        ),
                        Pregunta(
                            texto = "¿Cómo se vierte el baño espejo?",
                            opciones = listOf("Desde el centro hacia los bordes, en un solo movimiento", "Solo por los bordes", "En varias capas, repasando con espátula"),
                            correcta = 0,
                            explicacion = "Repasar cuando ya empezó a secar deja marcas en el acabado."
                        )
                    )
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
                    recetaId = "rec_2",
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
                    """.trimIndent(),
                    preguntas = listOf(
                        Pregunta(
                            texto = "¿A qué temperatura debe estar la crema vegetal antes de batir?",
                            opciones = listOf("Congelada", "A temperatura ambiente", "Refrigerada entre 4 °C y 8 °C"),
                            correcta = 2,
                            explicacion = "Debe estar refrigerada al menos 12 horas, nunca congelada."
                        ),
                        Pregunta(
                            texto = "¿A qué velocidad conviene empezar a batir?",
                            opciones = listOf("Velocidad media constante", "Máxima desde el inicio", "Lo más lento posible"),
                            correcta = 0,
                            explicacion = "A velocidad media el aire entra parejo y la crema dura firme más tiempo."
                        )
                    )
                ),
                Leccion(
                    id = "lec_2_2",
                    orden = 2,
                    recetaId = "rec_4",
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
                    """.trimIndent(),
                    preguntas = listOf(
                        Pregunta(
                            texto = "¿Por qué se agrieta la crema en el refrigerador?",
                            opciones = listOf("Por exceso de azúcar", "Por el frío seco y el aire directo", "Por usar crema vegetal"),
                            correcta = 1,
                            explicacion = "Guarda las tortas en cajas cerradas o en vitrinas con humedad controlada."
                        ),
                        Pregunta(
                            texto = "¿Qué torta se vende primero en la vitrina?",
                            opciones = listOf("La más reciente", "La más grande", "La más antigua, según la fecha de la etiqueta"),
                            correcta = 2,
                            explicacion = "Rotar por fecha asegura que todo lo que vendes esté fresco."
                        )
                    )
                )
            )
        )
    )

    fun obtenerPorId(id: String): Curso? = obtenerCursos().find { it.id == id }
}