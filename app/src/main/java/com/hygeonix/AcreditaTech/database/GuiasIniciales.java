package com.hygeonix.AcreditaTech.database;

import com.hygeonix.AcreditaTech.modelo.Guia;

/**
 * Las 40 guías de capacitación de la base original del proyecto
 * (AcreditaTech/base-de-datos/04_guias.sql): 5 técnicas + 5 de salud por oficio.
 * Oficios: 1 Electricidad Residencial, 2 Plomería, 3 Carpintería, 4 Albañilería.
 *
 * Solo se usan una vez, cuando se crea la base (DatosIniciales).
 */
final class GuiasIniciales {

    private GuiasIniciales() { }

    static Guia[] todas() {
        return new Guia[] {
            // E-G1 · tema E-T1
            new Guia(0, 1, 1, "E-G1", "E-T1",
                "Desenergizar y verificar antes de trabajar",
                "Antes de tocar: corta la corriente, avisa y comprueba que no hay tensión",
                "• Cuatro pasos antes de abrir cualquier caja, apagador o tablero:\n"
                + "   1. Corta el interruptor del circuito.\n"
                + "   2. Avisa a quienes estén en el lugar, y deja una nota o cubre el interruptor para que nadie lo suba.\n"
                + "   3. Comprueba con detector de tensión o multímetro que los cables no tienen corriente.\n"
                + "   4. Recién entonces trabaja.\n"
                + "• Prueba tu detector en un contacto que sí tenga corriente antes de usarlo, para saber que funciona.\n"
                + "• Que la luz no prenda no prueba que el cable esté sin corriente. En edificios y vecindades los circuitos suelen estar mal identificados.\n"
                + "• Al cambiar un tablero, bajar el general no apaga los cables que llegan del medidor. Esa parte sigue con corriente y le corresponde a CFE.",
                "Cuatro viñetas numeradas con un tablero, un aviso, un detector y una persona trabajando, con el cable de entrada del medidor resaltado en rojo."),
            // E-G2 · tema E-T2
            new Guia(0, 1, 1, "E-G2", "E-T2",
                "Protecciones y tablero",
                "El interruptor protege al cable: por qué se dispara y cómo no empeorarlo",
                "• Un interruptor que se baja casi siempre avisa de una sobrecarga (muchos aparatos) o de un corto.\n"
                + "• Nunca pongas un interruptor más grande para que “ya no se baje”. El que se calienta es el cable.\n"
                + "• Regla general de calibres: cable 14 AWG, interruptor hasta 15 A; 12 AWG, hasta 20 A; 10 AWG, hasta 30 A.\n"
                + "• Nunca puentees un fusible con una moneda o alambre.\n"
                + "• Si el interruptor se baja apenas lo subes, es probable que haya un corto. No insistas: revisa el circuito.\n"
                + "• Si el tablero es muy viejo, recomienda reemplazarlo.",
                "Tabla con tres cables de distinto grosor y su interruptor correspondiente, con una cruz roja sobre “interruptor grande, cable delgado”."),
            // E-G3 · tema E-T3
            new Guia(0, 1, 1, "E-G3", "E-T3",
                "Puesta a tierra y zonas húmedas",
                "Tierra física y baños: cómo instalar un contacto que no te electrocute",
                "• La tierra física da a la corriente un camino seguro si un aparato falla, en lugar de pasar por tu cuerpo.\n"
                + "• La tierra y el neutro solo se unen en el tablero principal. No los puentees en un contacto.\n"
                + "• En baños, cocinas, áreas de lavado y exteriores, usa contactos con protección por falla a tierra (ICFT) y apriétales el botón de prueba cada cierto tiempo.\n"
                + "• Si la instalación no tiene tierra, lo correcto es tender un conductor desde el tablero. El ICFT solo es una protección parcial.\n"
                + "• Una regadera eléctrica necesita circuito exclusivo, tierra y protección por falla a tierra. Nunca la conectes con extensión.",
                "Baño con un contacto ICFT junto al lavabo y una línea verde de tierra hacia el tablero; una cruz roja sobre “tierra conectada al neutro”."),
            // E-G4 · tema E-T4
            new Guia(0, 1, 1, "E-G4", "E-T4",
                "Conductores y conexiones",
                "Empalmes y cables viejos: conexiones que no se calientan ni se queman",
                "• Los empalmes se hacen con conectores adecuados y dentro de una caja con tapa que se pueda revisar. No se tapan con yeso ni solo con cinta.\n"
                + "• Antes de agregar un contacto a una instalación vieja, revisa el cable. Si el forro está reseco, quebradizo o con cobre visible, hay que reemplazar el circuito, no solo el tramo dañado.\n"
                + "• Escoge el calibre del cable según lo que va a alimentar.\n"
                + "• Señales de alerta: olor a quemado, cinta derretida, contactos calientes u oscuros, y focos que parpadean.",
                "Tres cajas en fila: empalme con cinta dentro del muro (cruz roja), conector sin caja (amarillo) y conector dentro de caja con tapa (palomita verde)."),
            // E-G5 · tema E-T5
            new Guia(0, 1, 1, "E-G5", "E-T5",
                "Cargas y ampliaciones",
                "Cálculo rápido de cargas: ¿aguanta tu tablero el aparato nuevo?",
                "• Lee la placa del aparato: ahí está su consumo en watts o amperes.\n"
                + "• Fórmula: amperes = watts ÷ volts. En vivienda se usa normalmente 127 V.\n"
                + "• Ejemplo: un horno de 2,000 W consume cerca de 15.7 A.\n"
                + "• Suma las cargas de todos los aparatos del circuito y compara con lo que aguantan el cable y el interruptor.\n"
                + "• Aparatos como minisplit, calentador o regadera eléctrica trabajan horas seguidas: dales circuito exclusivo y no los cargues al límite.\n"
                + "• Si la suma rebasa el interruptor general o el cable de entrada, no instales: recomienda ampliar la capacidad del servicio con CFE.",
                "Barra que se llena al sumar refrigerador, lavadora, horno y calentador, con un tablero de 30 A que se desborda."),
            // E-G6 · tema E-S1
            new Guia(0, 1, 2, "E-G6", "E-S1",
                "EPP eléctrico",
                "Tu equipo eléctrico: qué usar, cómo revisarlo y cuándo cambiarlo",
                "• Equipo mínimo: guantes dieléctricos, calzado dieléctrico, lentes de seguridad y herramienta con mango aislado.\n"
                + "• Los guantes de carnaza o de tela no protegen contra choque eléctrico.\n"
                + "• Antes de cada uso, revisa que guantes, calzado y herramienta no tengan cortes, grietas, resequedad ni mangos rotos.\n"
                + "• Si algo está dañado, ya no aísla: reemplázalo.\n"
                + "• Guarda los guantes limpios y sin doblar ni aplastar.",
                "Silueta de trabajador con las cuatro piezas señaladas y una lista de “revisa antes de usar”."),
            // E-G7 · tema E-S2
            new Guia(0, 1, 2, "E-G7", "E-S2",
                "Choque y arco eléctrico",
                "Choque y arco eléctrico: cómo pararte y qué evitar",
                "• El choque ocurre cuando la corriente pasa por tu cuerpo. El arco eléctrico es un destello con calor muy fuerte al fallar un tablero o un cable.\n"
                + "• Para subir o bajar un interruptor con corriente: párate de lado, voltea la cara y usa lentes o careta y guantes dieléctricos.\n"
                + "• No trabajes con manos mojadas, piso mojado ni en zonas húmedas. Corta la corriente y seca antes.\n"
                + "• Quítate anillos, cadenas y relojes metálicos, y evita ropa de fibras sintéticas que se derriten con el calor.\n"
                + "• Si alguien recibe un choque, corta la corriente antes de tocarlo y llama al 911.",
                "Trabajador de lado frente al tablero con la cara volteada, y un recuadro con el 911 y “corta la corriente primero”."),
            // E-G8 · tema E-S3
            new Guia(0, 1, 2, "E-G8", "E-S3",
                "Escaleras y trabajo en altura",
                "Escaleras y altura: trabajar seguro sin caerte",
                "• Cerca de instalaciones eléctricas usa escalera de fibra de vidrio o material aislante, no de metal.\n"
                + "• Apóyala sobre piso firme y pide que alguien la sujete. Como regla práctica, la base se separa 1 m de la pared por cada 4 m de altura.\n"
                + "• Mantén tres puntos de contacto al subir y no cargues herramienta en las manos; usa cinturón o bolsa.\n"
                + "• En azoteas, no trabajes cerca del borde sin protección. Para trabajos en altura usa arnés con un punto de anclaje firme.\n"
                + "• No trabajes en altura con lluvia o viento fuerte.",
                "Escalera inclinada con la regla 1:4 dibujada, trabajador con arnés anclado y un borde de azotea marcado en rojo."),
            // E-G9 · tema E-S4
            new Guia(0, 1, 2, "E-G9", "E-S4",
                "Postura y carga física",
                "Cuida tu espalda, hombros y cuello",
                "• Para cargar: dobla las rodillas, mantén la espalda recta y carga pegado al cuerpo. Divide el material y pide ayuda si pesa mucho.\n"
                + "• Al trabajar con los brazos arriba, haz pausas cortas, cambia de postura y usa un banco o escalera para quedar a la altura del trabajo.\n"
                + "• No esperes a que el dolor sea fuerte para parar.\n"
                + "• La NOM-036-1-STPS-2018 aplica al manejo manual de cargas desde 3 kg.",
                "Dos siluetas, una cargando mal con la espalda doblada (cruz roja) y otra con las rodillas dobladas y la carga pegada al cuerpo (palomita verde)."),
            // E-G10 · tema E-S5
            new Guia(0, 1, 2, "E-G10", "E-S5",
                "Polvo, herramientas y calor",
                "Polvo, ruido y calor en obra: protege tus ojos, pulmones, oídos y cuerpo",
                "• Al taladrar o picar muros y losas, usa lentes de seguridad y mascarilla contra polvo.\n"
                + "• Con herramienta ruidosa, como el rotomartillo, usa protección auditiva.\n"
                + "• En días de calor, toma agua antes de tener sed, descansa a la sombra y usa gorra.\n"
                + "• Señales de golpe de calor: mareo, piel muy caliente, confusión o desmayo. Llama al 911 y lleva a la persona a la sombra.",
                "Cuatro íconos (lentes, mascarilla, tapones u orejeras, botella de agua) con una alerta roja de golpe de calor."),
            // P-G1 · tema P-T1
            new Guia(0, 2, 1, "P-G1", "P-T1",
                "Cerrar el agua y detectar fugas",
                "Cerrar bien el agua y encontrar fugas sin romper de más",
                "• Antes de abrir cualquier llave o tubo: cierra la llave de paso general, y si la casa tiene tinaco, cierra también su salida. Si no, el tinaco sigue alimentando la tubería por gravedad.\n"
                + "• Abre una llave en la parte baja para vaciar la tubería antes de desarmar.\n"
                + "• Cambia las llaves de ángulo que no cierran bien.\n"
                + "• Para encontrar una fuga oculta: cierra todas las llaves y mira el medidor. Si gira, hay fuga.\n"
                + "• Cierra válvulas por tramos y observa en cuál se detiene el medidor; así ubicas el tramo sin romper de más.\n"
                + "• Revisa el WC con unas gotas de colorante en el tanque: si el color pasa a la taza sin jalar, hay fuga interna.\n"
                + "• Si la fuga está en la calle o en la banqueta, se reporta a SACMEX (en 2024 pedía hacerlo por LOCATEL, 55 5658-1111).",
                "Casa con tinaco y las dos llaves marcadas en rojo, y un medidor con la manecilla girando."),
            // P-G2 · tema P-T2
            new Guia(0, 2, 1, "P-G2", "P-T2",
                "Tinaco, cisterna y flotador",
                "Tinaco y cisterna: flotador, rebosadero y limpieza segura",
                "• Tinaco que se derrama: casi siempre falla el flotador. Ajústalo o cámbialo; no pongas un tubo más largo para que desagüe.\n"
                + "• El rebosadero es solo una seguridad; no debe estar tirando agua de forma constante.\n"
                + "• Limpieza de cisterna: cierra la entrada de agua, vacía, ventila bien y no entres solo. Una persona se queda afuera con una cuerda o arnés para sacarte si te mareas.\n"
                + "• Una cisterna cerrada puede tener poco oxígeno o gases.\n"
                + "• No mezcles cloro con otros productos, como ácido muriático.\n"
                + "• Si el tinaco o la cisterna están rotos, sucios o sin tapa, avísalo al cliente.",
                "Corte de tinaco con flotador y rebosadero señalados, y una cisterna con un ayudante afuera sosteniendo una cuerda."),
            // P-G3 · tema P-T3
            new Guia(0, 2, 1, "P-G3", "P-T3",
                "Tuberías y uniones",
                "Uniones y pruebas: que la tubería no gotee después",
                "• CPVC (agua caliente) se pega con pegamento para CPVC. El de PVC no está hecho para ese material.\n"
                + "• Pasos para pegar: cierra y vacía el agua, corta el tubo a escuadra, quita las rebabas, seca las puntas, aplica el pegamento y respeta el tiempo de secado antes de abrir el agua.\n"
                + "• Sigue siempre las instrucciones del fabricante del tubo y del pegamento.\n"
                + "• Antes de tapar un muro: presuriza la tubería con un manómetro, mantenla bajo presión el tiempo que marque el fabricante y comprueba que la presión no baje.\n"
                + "• Revisa cada unión con la tubería bajo presión.\n"
                + "• Resana el muro solo después de que pase la prueba.",
                "Cuatro viñetas del pegado (corte, rebaba, secado, pegamento) y un manómetro con la aguja estable."),
            // P-G4 · tema P-T4
            new Guia(0, 2, 1, "P-G4", "P-T4",
                "Drenaje y ventilación",
                "Drenaje: olores, sifones y agua que regresa",
                "• El sifón (la “U” de la coladera o del lavabo) guarda agua que bloquea los gases del drenaje. Si se seca, huele a drenaje: llénalo con agua.\n"
                + "• Una coladera sin sifón necesita una trampa.\n"
                + "• La tubería de ventilación no debe estar tapada.\n"
                + "• No tapes una coladera con cemento: el agua del piso se queda sin salida.\n"
                + "• Cuando el agua del drenaje regresa en lluvias, revisa si el atasco es de la casa o de la red.\n"
                + "• Si es de la casa, destapa con sonda y considera una válvula antirretorno. Si es de la red, repórtalo a SACMEX.",
                "Corte de un sifón con agua y otro seco, y una casa con una válvula antirretorno en la descarga."),
            // P-G5 · tema P-T5
            new Guia(0, 2, 1, "P-G5", "P-T5",
                "Calentadores y gas",
                "Calentadores y gas: instalación segura y qué hacer con una fuga",
                "• El monóxido de carbono (CO) no se ve ni huele y puede intoxicar o matar.\n"
                + "• No instales un calentador de gas dentro de un baño cerrado ni de una recámara sin ventilación. Debe ir en un lugar con ventilación permanente y con salida de gases al exterior.\n"
                + "• Si hay olor a gas: cierra la llave de paso, apaga cualquier flama, no accionas interruptores eléctricos, abre puertas y ventanas y sal.\n"
                + "• Nunca busques una fuga con fuego. Usa agua con jabón en las uniones: donde haya burbujas, hay fuga.\n"
                + "• Si no la encuentras, llama al 911 y a la empresa de gas.\n"
                + "• El gas L.P. es más pesado que el aire y se acumula en la parte baja del lugar.",
                "Baño cerrado con una cruz roja y un calentador en un patio con una palomita; una botella de agua jabonosa con burbujas en una unión."),
            // P-G6 · tema P-S1
            new Guia(0, 2, 2, "P-G6", "P-S1",
                "EPP de plomería",
                "Tu equipo de plomería: qué usar y cuándo",
                "• Equipo básico: guantes (de hule o nitrilo para agua y químicos, de carnaza para trabajo con herramienta), calzado antiderrapante, lentes de seguridad y mascarilla.\n"
                + "• Usa lentes siempre que cortes tubería o rompas muros y pisos; las esquirlas pueden dañar un ojo en un instante.\n"
                + "• El calzado antiderrapante evita resbalones en pisos mojados.\n"
                + "• Revisa tu equipo antes de cada trabajo y cámbialo si está roto.",
                "Silueta del trabajador con cuatro piezas señaladas y un recuadro “usa lentes al cortar o romper”."),
            // P-G7 · tema P-S2
            new Guia(0, 2, 2, "P-G7", "P-S2",
                "Químicos, pegamentos y vapores",
                "Pegamentos, cloro y vapores: cómo no intoxicarte",
                "• Los pegamentos y limpiadores sueltan vapores que marean y se inflaman. Ventila, tapa el bote entre usos, usa guantes y mantenlo lejos de flamas.\n"
                + "• No mezcles cloro con otros productos, como ácido muriático, sosa o limpiadores: pueden liberar gases tóxicos.\n"
                + "• Usa un producto a la vez y enjuaga bien entre uno y otro.\n"
                + "• Si sientes mareo, tos o ardor en ojos o garganta, sal a un lugar con aire fresco.",
                "Bote tapado junto a una ventana abierta, y un símbolo de “no mezclar” sobre dos botellas de químicos."),
            // P-G8 · tema P-S3
            new Guia(0, 2, 2, "P-G8", "P-S3",
                "Cisternas, registros y azoteas",
                "Cisternas, registros y azoteas: entrar y subir con seguridad",
                "• Espacios cerrados (cisternas, registros, pozos): ventila, no entres solo y deja a alguien afuera con una cuerda o arnés.\n"
                + "• Sal de inmediato si te mareas o sientes falta de aire.\n"
                + "• En azoteas: no trabajes cerca del borde sin protección. Usa arnés con un punto de anclaje firme y una escalera sobre piso firme.\n"
                + "• No trabajes en altura con lluvia o viento fuerte.",
                "Dos escenas: un registro con un ayudante afuera, y una azotea con un trabajador con arnés anclado lejos del borde."),
            // P-G9 · tema P-S4
            new Guia(0, 2, 2, "P-G9", "P-S4",
                "Postura y carga física",
                "Cuida tus rodillas, espalda y hombros",
                "• Trabajando de rodillas o agachado: usa rodilleras o un cojín, cambia de postura y haz pausas cortas.\n"
                + "• Para cargar tinacos, bombas y rollos: dobla las rodillas, mantén la espalda recta y carga pegado al cuerpo. Divide la carga o pide ayuda si pesa mucho.\n"
                + "• No esperes a que el dolor sea fuerte para parar.\n"
                + "• La NOM-036-1-STPS-2018 aplica al manejo manual de cargas desde 3 kg.",
                "Dos siluetas: una con la espalda doblada (cruz roja) y otra con las rodillas dobladas y la carga pegada al cuerpo (palomita verde)."),
            // P-G10 · tema P-S5
            new Guia(0, 2, 2, "P-G10", "P-S5",
                "Soplete, aguas negras e higiene",
                "Soplete, aguas negras e higiene",
                "• Antes de usar el soplete: retira o protege madera, tela y plástico, usa guantes y lentes, y ten agua o un extintor a la mano.\n"
                + "• Apaga el soplete y revisa que no queden brasas antes de irte.\n"
                + "• Con aguas negras o drenajes: usa guantes impermeables, cubre tus heridas y lávate manos y antebrazos con agua y jabón antes de comer o tocarte la cara.\n"
                + "• Si te cortas con algo del drenaje, lava la herida de inmediato y busca atención médica.",
                "Soplete con un extintor al lado y materiales inflamables apartados, y un lavado de manos con jabón."),
            // C-G1 · tema C-T1
            new Guia(0, 3, 1, "C-G1", "C-T1",
                "Corte y maquinaria segura",
                "Sierra y maquinaria: guardas, empujadores y desconectar antes de ajustar",
                "• Nunca quites la guarda de la sierra, aunque estorbe. Protege tus manos del disco.\n"
                + "• La cuchilla divisora evita que la tabla se cierre sobre el disco y salga disparada hacia ti.\n"
                + "• En cortes angostos, usa un empujador o un tope. Tu mano no debe quedar cerca del disco.\n"
                + "• Antes de cambiar el disco o ajustar la máquina: apágala, desconéctala de la corriente y espera a que todo se detenga por completo.\n"
                + "• Revisa que el disco esté afilado y la pieza bien sujeta antes de cortar.",
                "Sierra de mesa con la guarda, la cuchilla divisora y un empujador señalados, y un cable desconectado con un recuadro “desconecta antes de tocar”."),
            // C-G2 · tema C-T2
            new Guia(0, 3, 1, "C-G2", "C-T2",
                "Medición, trazo y ensamble",
                "Medir bien, trazar y ensamblar para que el mueble dure",
                "• Mide en varios puntos (arriba, en medio y abajo), porque los muros rara vez están a plomo, sobre todo en construcciones viejas o con hundimientos.\n"
                + "• Revisa con nivel y plomada, usa la medida menor y deja holgura para ajustar.\n"
                + "• “Mide dos veces, corta una.”\n"
                + "• No atornilles directo al canto de aglomerado o MDF: se desgarra.\n"
                + "• Usa tarugos con adhesivo para madera o tornillos de ensamble, y haz un barreno guía antes de atornillar.\n"
                + "• El pegamento solo no soporta carga.",
                "Pared con tres alturas de medición marcadas y una tabla con un tarugo y un tornillo bien colocados."),
            // C-G3 · tema C-T3
            new Guia(0, 3, 1, "C-G3", "C-T3",
                "Materiales y fijación",
                "Materiales y fijación: humedad, tablaroca y muros",
                "• Humedad: el aglomerado y el MDF sin sellar se hinchan y se deshacen. Para gabinetes cerca de agua usa material resistente a la humedad o melamina con todos los cantos sellados.\n"
                + "• Separa la base del piso con zoclo para que el agua no suba.\n"
                + "• Tablaroca: no soporta carga por sí sola. Fija en los postes metálicos (bastidores) o refuerza con una tabla anclada a dos o más postes.\n"
                + "• Muros de concreto o tabique: usa taquetes y tornillos adecuados a ese material.\n"
                + "• Calcula el peso del mueble y de lo que va a cargar antes de elegir la fijación.",
                "Corte de un muro de tablaroca con los postes marcados y un tornillo bien fijado; un gabinete bajo la tarja con zoclo."),
            // C-G4 · tema C-T4
            new Guia(0, 3, 1, "C-G4", "C-T4",
                "Acabados y productos químicos",
                "Acabados y químicos: barniz, thinner y trapos con riesgo de incendio",
                "• Antes de barnizar: lija, quita el polvo con trapo seco o aspirado y comprueba que la madera esté seca. La humedad y el polvo arruinan el acabado.\n"
                + "• Aplica capas delgadas y respeta el tiempo de secado entre ellas, según el fabricante.\n"
                + "• Trapos con aceite o barniz pueden calentarse solos y provocar un incendio si se amontonan.\n"
                + "• Extiéndelos a secar al aire libre, lejos del calor, o sumérgelos en agua dentro de un recipiente metálico con tapa.\n"
                + "• Guarda los solventes tapados, lejos de calor y chispas.",
                "Trapos arrugados en bolsa con una cruz roja, trapos extendidos al aire y un bote metálico con agua y tapa."),
            // C-G5 · tema C-T5
            new Guia(0, 3, 1, "C-G5", "C-T5",
                "Instalación en sitio",
                "Instalar en sitio: puertas, clósets y trabajo en casas ocupadas",
                "• Puertas que rozan: revisa primero que el marco esté a plomo y a escuadra y que las bisagras estén firmes. Solo rebaja lo necesario.\n"
                + "• No cortes a ojo: un corte de más no se puede deshacer.\n"
                + "• Trabajo en casas ocupadas: haz los cortes en un área aparte (patio, azotea o taller), con aspiración.\n"
                + "• Cubre los muebles, usa mascarilla y limpia con aspiradora, sin barrer en seco.\n"
                + "• Si hay niños o personas mayores, avisa cuándo habrá ruido y polvo.",
                "Puerta con nivel sobre el marco y bisagras señaladas, y un patio con una mesa de corte y una aspiradora."),
            // C-G6 · tema C-S1
            new Guia(0, 3, 2, "C-G6", "C-S1",
                "EPP de carpintería",
                "Tu equipo de carpintería: qué usar siempre",
                "• Equipo básico: lentes de seguridad, protección auditiva, mascarilla contra polvo y calzado de seguridad.\n"
                + "• Usa lentes siempre que cortes, lijes o cepilles: las astillas y el polvo dañan los ojos en un instante.\n"
                + "• Revisa tu equipo antes de cada trabajo y cámbialo si está roto o sucio.\n"
                + "• Un equipo bueno que no usas no te protege.",
                "Silueta del trabajador con cuatro piezas señaladas y un recuadro “lentes siempre que haya corte o lijado”."),
            // C-G7 · tema C-S2
            new Guia(0, 3, 2, "C-G7", "C-S2",
                "Ruido y polvo de madera",
                "Ruido y polvo de madera: cuida tus oídos y tus pulmones",
                "• El ruido de sierras y cepillos daña el oído poco a poco y sin dolor. Acostumbrarse no lo hace menos dañino.\n"
                + "• Usa tapones u orejeras adecuados. El algodón no protege bien.\n"
                + "• El polvo de madera irrita ojos, nariz y pulmones.\n"
                + "• Limpia con aspiradora o trapo húmedo; no soples ni barras en seco, porque levantas el polvo.\n"
                + "• Usa mascarilla contra polvo al lijar, cortar o limpiar.",
                "Orejeras junto a una sierra, y una aspiradora con una cruz roja sobre un soplete de aire."),
            // C-G8 · tema C-S3
            new Guia(0, 3, 2, "C-G8", "C-S3",
                "Máquinas y herramientas",
                "Máquinas y herramientas: ropa, sujeción y filo",
                "• Ropa ajustada, mangas arriba, pelo recogido, sin cadenas ni pulseras. Lo suelto se enreda en piezas que giran.\n"
                + "• No uses guantes de tela cerca de partes giratorias.\n"
                + "• Un disco o cuchilla sin filo se atora y la máquina rebota. Afila o cambia el disco.\n"
                + "• Sujeta la pieza con prensas o topes antes de cortar.\n"
                + "• Si algo falla, apaga y desconecta antes de intentar sacar la pieza.",
                "Silueta con ropa suelta (cruz roja) y con ropa ajustada (palomita), y una pieza sujeta con prensa."),
            // C-G9 · tema C-S4
            new Guia(0, 3, 2, "C-G9", "C-S4",
                "Postura y carga física",
                "Cuida tu espalda y tu cuello en el taller",
                "• Al lijar o cepillar: ajusta la mesa a la altura de tu cadera, cambia de postura y haz pausas cortas.\n"
                + "• No trabajes encorvado por horas.\n"
                + "• Hojas de triplay o MDF: pesan mucho. Cárgalas entre dos o con un carrito, doblando las rodillas y con la espalda recta.\n"
                + "• No esperes a que el dolor sea fuerte para parar.\n"
                + "• La NOM-036-1-STPS-2018 aplica al manejo manual de cargas desde 3 kg.",
                "Mesa a la altura de la cadera con un trabajador derecho, y dos personas cargando una hoja entre dos."),
            // C-G10 · tema C-S5
            new Guia(0, 3, 2, "C-G10", "C-S5",
                "Solventes, incendio y fatiga",
                "Solventes, incendios y cansancio",
                "• Con thinner, barniz o pegamentos: ventila, usa mascarilla para vapores y guantes, y aléjalos de calentadores, focos calientes y chispas.\n"
                + "• Los vapores marean y se inflaman.\n"
                + "• Ten un extintor o agua cerca del área de trabajo.\n"
                + "• Cansancio: con máquinas, un descuido puede costar un dedo. Haz pausas y no uses sierras cuando estés agotado.\n"
                + "• Deja los cortes difíciles para cuando estés descansado.",
                "Taller con ventana abierta, un extintor junto a la puerta y un reloj que marca una pausa cada cierto tiempo."),
            // A-G1 · tema A-T1
            new Guia(0, 4, 1, "A-G1", "A-T1",
                "Trazo, nivel y plomo",
                "Trazo, nivel y plomo: que el muro salga derecho desde la primera hilada",
                "• Un error en la primera hilada se arrastra hasta arriba. Revísala con cuidado antes de seguir.\n"
                + "• Para el trazo usa hilo guía tensado entre estacas, y comprueba la escuadra con el triángulo 3-4-5: mide 3 m en un lado, 4 m en el otro y la diagonal debe dar 5 m.\n"
                + "• Para el nivel usa un nivel largo o una manguera de nivel, no solo un nivel corto en un punto.\n"
                + "• Para el plomo revisa con plomada o nivel cada pocas hiladas, y corrige de inmediato mientras la mezcla está fresca.\n"
                + "• No escondas un defecto con aplanado grueso: agrega peso y se puede desprender.",
                "Cuarto con hilos y estacas, el triángulo 3-4-5 marcado y un muro con una plomada."),
            // A-G2 · tema A-T2
            new Guia(0, 4, 1, "A-G2", "A-T2",
                "Muros, castillos y dalas",
                "Muros, castillos y dalas: lo que sostiene la casa en un sismo",
                "• Traslapa las piezas para que las juntas verticales no coincidan entre hiladas. Si coinciden, se forma una línea débil donde se agrieta.\n"
                + "• Rellena bien de mortero las juntas horizontales y verticales.\n"
                + "• Los castillos y las dalas van en esquinas, extremos, intersecciones y en la parte alta del muro. Llevan varilla y estribos.\n"
                + "• En la CDMX, con sismos, un muro sin castillos ni dalas puede desplomarse.\n"
                + "• Las separaciones, el armado y el anclaje los define el proyecto y las normas; no los cambies para ahorrar.",
                "Muro con tabiques traslapados, castillos y dala de cerramiento señalados, y otro muro sin ellos agrietado."),
            // A-G3 · tema A-T3
            new Guia(0, 4, 1, "A-G3", "A-T3",
                "Mezclas, concreto y curado",
                "Mezclas, concreto y curado",
                "• Mezcla: cemento y arena limpia en la proporción indicada. La arena con tierra o arcilla impide que el cemento se pegue.\n"
                + "• Agrega el agua poco a poco hasta tener consistencia plástica. Demasiada agua debilita y agrieta la mezcla.\n"
                + "• Usa la mezcla antes de que empiece a endurecer; no la rehidrates.\n"
                + "• Curado: después de colar, mantén el concreto húmedo con riego frecuente o costales mojados, protegido del sol directo y de la lluvia.\n"
                + "• Si se seca muy rápido, se agrieta y queda más débil. La duración del curado la marca el proyecto.",
                "Tres botes de mezcla (muy líquida, plástica, seca), y una losa con costales mojados y una manguera."),
            // A-G4 · tema A-T4
            new Guia(0, 4, 1, "A-G4", "A-T4",
                "Ranuras e impermeabilización",
                "Ranuras para instalaciones e impermeabilización de azoteas",
                "• Ranuras en muros: usa ranuras verticales y poco profundas, entre castillos.\n"
                + "• No cortes un castillo ni una varilla, ni abras ranuras horizontales largas: debilitan el muro.\n"
                + "• Si necesitas pasar por un elemento estructural, consulta al responsable de la obra.\n"
                + "• Impermeabilizar: limpia, repara y sella las grietas, da pendiente hacia la bajada pluvial, destapa la bajada y aplica primario.\n"
                + "• Trabaja en un día sin lluvia y respeta los tiempos de secado que marque el fabricante.\n"
                + "• Nunca apliques sobre polvo, humedad o charcos.",
                "Muro con una ranura vertical bien hecha y otra horizontal con cruz roja, y una azotea con pendiente y bajada pluvial señaladas."),
            // A-G5 · tema A-T5
            new Guia(0, 4, 1, "A-G5", "A-T5",
                "Estructura existente y sismo",
                "Muros de carga, grietas y sismo",
                "• Muro de carga: sostiene la losa y los pisos de arriba. No lo derribes sin confirmación de un ingeniero estructural o del responsable de obra.\n"
                + "• A simple vista no siempre se distingue de un muro divisorio.\n"
                + "• Si es divisorio, apuntala antes y retíralo por partes.\n"
                + "• Grietas después de un sismo: una grieta en X, diagonal, escalonada o que cruza un castillo puede indicar daño estructural.\n"
                + "• No la tapes: pega un testigo de yeso para ver si sigue creciendo y recomienda que un especialista la revise.\n"
                + "• Avisa al cliente por escrito de lo que viste.",
                "Planta con muro de carga y divisorio sombreados distinto, y un muro con grieta en X y un testigo de yeso."),
            // A-G6 · tema A-S1
            new Guia(0, 4, 2, "A-G6", "A-S1",
                "EPP de obra",
                "Tu equipo de obra: casco, botas, lentes y guantes",
                "• Equipo básico: casco, botas de seguridad con casquillo y suela antiderrapante, lentes de seguridad y guantes de trabajo.\n"
                + "• Usa casco siempre que haya trabajo arriba de ti o materiales que puedan caer.\n"
                + "• Las botas con casquillo protegen los pies de golpes y de clavos en el piso.\n"
                + "• Revisa tu equipo antes de cada jornada y cámbialo si está roto o vencido.\n"
                + "• Un casco golpeado fuerte debe cambiarse aunque se vea bien.",
                "Silueta del trabajador con cuatro piezas señaladas y un recuadro “casco siempre con trabajo arriba”."),
            // A-G7 · tema A-S2
            new Guia(0, 4, 2, "A-G7", "A-S2",
                "Cemento, polvo y piel",
                "Cemento, polvo y piel: protege tu piel y tus pulmones",
                "• El cemento húmedo irrita y puede quemar la piel si se queda mucho tiempo en contacto.\n"
                + "• Usa guantes impermeables y botas, cambia la ropa empapada de mezcla y lávate con agua limpia en cuanto te caiga.\n"
                + "• El polvo de concreto y tabique daña ojos y pulmones con el tiempo.\n"
                + "• Al cortar, picar o lijar, usa mascarilla contra polvo y lentes.\n"
                + "• Humedece un poco la superficie antes de cortar para levantar menos polvo, y no barras en seco.",
                "Manos con guantes impermeables junto a una revolvedora, y una mascarilla y lentes junto a una cortadora de disco."),
            // A-G8 · tema A-S3
            new Guia(0, 4, 2, "A-G8", "A-S3",
                "Andamios, escaleras y altura",
                "Andamios, escaleras y altura sin caerte",
                "• Andamio seguro: nivelado, con plataforma completa, barandales y acceso seguro. Nunca tablones sueltos.\n"
                + "• Revísalo cada día antes de subir.\n"
                + "• Escalera: sobre piso firme, con alguien que la sujete y con tres puntos de contacto al subir.\n"
                + "• En azoteas o a más de 1.80 m de altura: arnés con un punto de anclaje firme. No trabajes cerca del borde sin protección.\n"
                + "• No trabajes en altura con lluvia o viento fuerte.",
                "Andamio con barandales y plataforma completa, y un trabajador con arnés anclado lejos del borde."),
            // A-G9 · tema A-S4
            new Guia(0, 4, 2, "A-G9", "A-S4",
                "Postura y carga física",
                "Cuida tu espalda y tus rodillas en la obra",
                "• Un bulto de cemento pesa unos 50 kg: cárgalo entre dos o usa una carretilla.\n"
                + "• Para cargar: dobla las rodillas, mantén la espalda recta y carga pegado al cuerpo.\n"
                + "• Trabajando abajo (pegando tabique, colocando piso, resanando): usa rodilleras o un banquito, cambia de postura y haz pausas cortas.\n"
                + "• No esperes a que el dolor sea fuerte para parar.\n"
                + "• La NOM-036-1-STPS-2018 aplica al manejo manual de cargas desde 3 kg.",
                "Dos trabajadores cargando un bulto entre dos, y un carretillero con la espalda recta."),
            // A-G10 · tema A-S5
            new Guia(0, 4, 2, "A-G10", "A-S5",
                "Herramienta eléctrica y calor",
                "Herramienta eléctrica y calor en obra",
                "• Antes de usar rotomartillo, esmeriladora, revolvedora o sierra: revisa el cable y la guarda.\n"
                + "• No uses cables pelados ni extensiones tiradas en charcos: puedes recibir un choque.\n"
                + "• Desconecta la máquina antes de ajustarla o cambiar el disco.\n"
                + "• Usa protección auditiva con herramienta ruidosa.\n"
                + "• Calor: toma agua antes de tener sed, descansa a la sombra y usa gorra. El golpe de calor causa mareo, piel muy caliente, confusión o desmayo.\n"
                + "• Si ocurre, lleva a la persona a la sombra y llama al 911.",
                "Esmeriladora con la guarda señalada y un cable en un charco con cruz roja, y una botella de agua con una sombra.")
        };
    }
}
