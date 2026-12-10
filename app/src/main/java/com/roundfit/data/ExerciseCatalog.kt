package com.roundfit.data

object ExerciseCatalog {
    val all: List<Exercise> = listOf(
        e("polichinelo", "Polichinelo", "Abra pernas e braços ao mesmo tempo; aterrisse macio e mantenha o tronco alto.", "Cardio", 1, Impact.MEDIUM, "Corpo inteiro"),
        e("polichinelo-sem-salto", "Polichinelo sem salto", "Alterne os pés lateralmente enquanto os braços sobem; mantenha o impacto baixo.", "Cardio", 1, Impact.LOW, "Corpo inteiro"),
        e("joelho-alto", "Corrida com joelhos altos", "Corra parado elevando os joelhos até uma altura confortável, com passada leve.", "Cardio", 2, Impact.HIGH, "Core, quadríceps"),
        e("marcha-joelho", "Marcha com joelho alto", "Marche sem saltar, elevando um joelho por vez e estabilizando o quadril.", "Cardio", 1, Impact.LOW, "Core, quadríceps"),
        e("calcanhar-gluteo", "Calcanhar no glúteo", "Alterne os calcanhares em direção aos glúteos e deixe os braços acompanharem o ritmo.", "Cardio", 1, Impact.MEDIUM, "Posterior da coxa"),
        e("patinador", "Patinador lateral", "Desloque o peso de um lado ao outro; use braços para equilibrar e pouse com joelho flexionado.", "Cardio", 2, Impact.HIGH, "Glúteos, pernas"),
        e("deslocamento-lateral", "Deslocamento lateral", "Dê passos rápidos para os lados sem cruzar os pés; mantenha o centro de gravidade baixo.", "Cardio", 1, Impact.LOW, "Pernas, core"),
        e("caminhada-urso", "Caminhada do urso", "Com mãos sob os ombros e joelhos próximos do chão, avance devagar sem balançar o quadril.", "Cardio", 3, Impact.MEDIUM, "Ombros, core"),
        e("escalador", "Escalador", "Em prancha alta, leve um joelho ao peito por vez sem perder a linha dos ombros ao quadril.", "Cardio", 2, Impact.MEDIUM, "Core, ombros"),
        e("escalador-lento", "Escalador controlado", "Faça o escalador em ritmo lento, pausando quando o joelho chegar perto do peito.", "Core", 2, Impact.LOW, "Core, flexores do quadril"),
        e("prancha-polichinelo", "Polichinelo em prancha", "Na prancha alta, afaste e aproxime os pés; reduza a amplitude se a lombar perder estabilidade.", "Cardio", 3, Impact.HIGH, "Core, ombros"),
        e("burpee-passo", "Burpee com passo atrás", "Agache, leve um pé de cada vez para trás, retorne e suba sem saltar.", "Cardio", 2, Impact.MEDIUM, "Corpo inteiro"),
        e("burpee", "Burpee", "Agache, apoie as mãos, estenda as pernas, retorne e finalize com salto opcional.", "Cardio", 4, Impact.HIGH, "Corpo inteiro"),
        e("agachamento", "Agachamento", "Leve o quadril para trás, mantenha o peito aberto e empurre o chão para subir.", "Pernas", 1, Impact.LOW, "Quadríceps, glúteos"),
        e("agachamento-pausa", "Agachamento com pausa", "Desça com controle, pause um segundo no ponto confortável e suba mantendo os joelhos alinhados.", "Pernas", 2, Impact.LOW, "Quadríceps, glúteos"),
        e("agachamento-alcance", "Agachamento com alcance", "Agache e, ao subir, alcance os braços acima da cabeça sem arquear a lombar.", "Pernas", 1, Impact.LOW, "Pernas, ombros"),
        e("agachamento-unilateral", "Agachamento dividido", "Mantenha uma perna à frente e outra atrás; desça verticalmente e troque os lados.", "Pernas", 2, Impact.LOW, "Glúteos, quadríceps"),
        e("afundo-reverso", "Afundo reverso", "Dê um passo para trás, desça até onde houver controle e retorne pressionando o calcanhar da frente.", "Pernas", 2, Impact.LOW, "Glúteos, quadríceps"),
        e("afundo-alternado", "Afundo alternado", "Alterne as pernas em passadas estáveis; mantenha o tronco empilhado sobre o quadril.", "Pernas", 2, Impact.MEDIUM, "Glúteos, quadríceps"),
        e("afundo-lateral", "Afundo lateral", "Dê um passo para o lado, flexione a perna que recebeu o peso e empurre o chão para voltar.", "Pernas", 2, Impact.LOW, "Glúteos, adutores"),
        e("afundo-curtsey", "Afundo cruzado", "Leve a perna para trás e cruzada, mantendo o joelho da frente acompanhando a ponta do pé.", "Pernas", 2, Impact.LOW, "Glúteos, pernas"),
        e("hinge-unilateral", "Inclinação unilateral", "Incline o tronco como uma peça única enquanto uma perna se estende para trás.", "Pernas", 3, Impact.LOW, "Posterior, glúteos"),
        e("ponte-gluteo", "Ponte de glúteos", "Deitado, pressione os pés no chão e eleve o quadril sem comprimir a lombar.", "Pernas", 1, Impact.LOW, "Glúteos, posterior"),
        e("ponte-unilateral", "Ponte unilateral", "Eleve uma perna e suba o quadril com a outra, mantendo a bacia nivelada.", "Pernas", 3, Impact.LOW, "Glúteos, posterior"),
        e("elevacao-quadril", "Elevação de quadril", "Parta sentado ou deitado, contraia os glúteos no alto e desça em ritmo controlado.", "Pernas", 1, Impact.LOW, "Glúteos"),
        e("panturrilha", "Elevação de panturrilha", "Suba na ponta dos pés, faça uma pausa curta no alto e desça lentamente.", "Pernas", 1, Impact.LOW, "Panturrilhas"),
        e("cadeira-parede", "Cadeira na parede", "Apoie as costas, flexione os joelhos em posição confortável e respire sem prender o ar.", "Pernas", 2, Impact.LOW, "Quadríceps"),
        e("flexao", "Flexão de braços", "Mãos sob ou pouco além dos ombros; desça o peito em bloco e empurre o chão.", "Força", 2, Impact.LOW, "Peito, tríceps"),
        e("flexao-inclinada", "Flexão inclinada", "Apoie as mãos em uma superfície firme e elevada; mantenha o corpo alinhado ao descer.", "Força", 1, Impact.LOW, "Peito, tríceps"),
        e("flexao-joelhos", "Flexão com joelhos apoiados", "Com joelhos no chão, mantenha quadril alinhado e faça uma amplitude que preserve o controle.", "Força", 1, Impact.LOW, "Peito, tríceps"),
        e("flexao-diamante", "Flexão fechada", "Aproxime as mãos sob o peito e mantenha os cotovelos apontando para trás.", "Força", 3, Impact.LOW, "Tríceps, peito"),
        e("flexao-aberta", "Flexão aberta", "Use uma base um pouco mais larga, mantendo os ombros longe das orelhas.", "Força", 2, Impact.LOW, "Peito, ombros"),
        e("flexao-pike", "Flexão em V", "Eleve o quadril, flexione os cotovelos e leve a cabeça em direção ao chão com controle.", "Força", 3, Impact.LOW, "Ombros, tríceps"),
        e("toque-ombro", "Prancha com toque no ombro", "Na prancha alta, toque o ombro oposto alternando sem deixar o quadril girar.", "Core", 2, Impact.LOW, "Core, ombros"),
        e("prancha-antebraco", "Prancha de antebraços", "Apoie antebraços e pontas dos pés, contraia abdômen e glúteos e respire de forma contínua.", "Core", 2, Impact.LOW, "Core"),
        e("prancha-lateral-direita", "Prancha lateral direita", "Apoie o antebraço direito, empilhe os pés ou use o joelho de baixo e eleve o quadril.", "Core", 2, Impact.LOW, "Oblíquos"),
        e("prancha-lateral-esquerda", "Prancha lateral esquerda", "Apoie o antebraço esquerdo, empilhe os pés ou use o joelho de baixo e eleve o quadril.", "Core", 2, Impact.LOW, "Oblíquos"),
        e("dead-bug", "Inseto morto", "Deitado, mova braço e perna opostos sem perder o contato da lombar com o chão.", "Core", 2, Impact.LOW, "Abdômen profundo"),
        e("bird-dog", "Cão-pássaro", "Em quatro apoios, estenda braço e perna opostos e retorne sem rodar a bacia.", "Core", 2, Impact.LOW, "Core, costas"),
        e("hollow", "Isometria canoa", "Mantenha ombros e pernas levemente elevados; dobre joelhos para reduzir a alavanca.", "Core", 3, Impact.LOW, "Abdômen"),
        e("abdominal-reverso", "Abdominal reverso", "Aproxime os joelhos do peito usando o abdômen, sem embalar o corpo.", "Core", 2, Impact.LOW, "Abdômen inferior"),
        e("abdominal-curto", "Abdominal curto", "Eleve as escápulas alguns centímetros, olhando para cima e sem puxar o pescoço.", "Core", 1, Impact.LOW, "Abdômen"),
        e("bicicleta", "Abdominal bicicleta", "Alterne cotovelo e joelho opostos com rotação confortável e ritmo controlado.", "Core", 3, Impact.LOW, "Abdômen, oblíquos"),
        e("torcao-sentado", "Torção sentada", "Sentado, incline levemente o tronco e gire o peito de um lado ao outro sem colapsar.", "Core", 2, Impact.LOW, "Oblíquos"),
        e("elevacao-pernas", "Elevação de pernas", "Eleve as pernas com a lombar apoiada; flexione os joelhos se necessário.", "Core", 3, Impact.LOW, "Abdômen inferior"),
        e("tesoura", "Tesoura de pernas", "Alterne as pernas em baixa amplitude e mantenha o abdômen ativo para proteger a lombar.", "Core", 2, Impact.LOW, "Abdômen inferior"),
        e("superman", "Super-homem", "De bruços, eleve braços e pernas poucos centímetros, alongando o corpo sem forçar o pescoço.", "Costas", 2, Impact.LOW, "Lombar, glúteos"),
        e("elevacao-y", "Elevação em Y", "De bruços, forme um Y com os braços e eleve-os levemente mantendo as costelas apoiadas.", "Costas", 2, Impact.LOW, "Costas, ombros"),
        e("mergulho-cadeira", "Mergulho em cadeira", "Com cadeira firme, flexione os cotovelos pouco a pouco e mantenha os ombros longe das orelhas.", "Força", 3, Impact.LOW, "Tríceps"),
        e("inchworm", "Caminhada das mãos", "Incline-se, caminhe com as mãos até uma prancha e retorne sem arredondar bruscamente a lombar.", "Mobilidade", 2, Impact.LOW, "Posterior, ombros"),
        e("cao-olhando-baixo", "Cão olhando para baixo", "Empurre o chão, leve o quadril para trás e alterne a flexão dos joelhos para mobilizar a cadeia posterior.", "Mobilidade", 1, Impact.LOW, "Ombros, posterior"),
        e("cobra", "Extensão suave", "De bruços, apoie as mãos e eleve o peito somente até onde a lombar ficar confortável.", "Mobilidade", 1, Impact.LOW, "Peito, abdômen"),
        e("prancha-cao", "Prancha para cão", "Da prancha, leve o quadril para trás e retorne com o corpo alinhado.", "Mobilidade", 2, Impact.LOW, "Ombros, core"),
        e("caminhada-prancha", "Caminhada em prancha", "Mova as mãos lateralmente e acompanhe com os pés, mantendo o tronco firme.", "Força", 3, Impact.LOW, "Ombros, core"),
        e("alcance-caranguejo", "Alcance do caranguejo", "Em apoio de mãos e pés, eleve o quadril e alcance um braço para trás alternando os lados.", "Mobilidade", 2, Impact.LOW, "Ombros, quadril"),
        e("sentar-levantar", "Sentar e levantar", "Use uma cadeira estável como referência; sente com controle e levante pressionando os pés.", "Pernas", 1, Impact.LOW, "Pernas, glúteos"),
        e("bom-dia", "Bom-dia sem carga", "Com mãos no peito, leve o quadril para trás e volte mantendo a coluna neutra.", "Pernas", 1, Impact.LOW, "Posterior, glúteos"),
        e("afundo-isometrico", "Afundo isométrico", "Sustente uma passada baixa com respiração contínua e troque o lado no intervalo seguinte.", "Pernas", 2, Impact.LOW, "Quadríceps, glúteos"),
        e("frogger", "Frogger", "Da prancha, leve os pés para perto das mãos e retorne em ritmo controlado, sem colapsar os ombros.", "Cardio", 3, Impact.MEDIUM, "Quadril, core"),
        e("seal-jack", "Polichinelo com braços", "Abra e feche braços e pernas em base confortável; retire o salto para reduzir o impacto.", "Cardio", 1, Impact.MEDIUM, "Corpo inteiro"),
        e("toque-ponta", "Toque nas pontas dos pés", "Alterne o toque à frente com joelhos macios e tronco longo.", "Cardio", 1, Impact.LOW, "Posterior, core"),
        e("flexao-escapular", "Flexão escapular", "Na prancha, afaste e aproxime as escápulas sem dobrar os cotovelos.", "Força", 2, Impact.LOW, "Serrátil, ombros"),
        e("bear-tap", "Prancha de urso com toque", "Com joelhos pairando, toque uma mão no ombro oposto e alterne sem girar o tronco.", "Core", 3, Impact.LOW, "Core, ombros"),
        e("agachamento-estocada", "Agachamento para estocada", "Agache, leve um pé para trás e retorne; alterne lados sem perder a postura.", "Cardio", 3, Impact.MEDIUM, "Pernas, glúteos"),
    )

    private fun e(
        id: String,
        name: String,
        instructions: String,
        category: String,
        difficulty: Int,
        impact: Impact,
        vararg muscles: String,
    ): Exercise {
        val muscleText = muscles.joinToString(" ").lowercase()
        val restrictions = buildSet {
            if (impact != Impact.LOW) {
                add(Limitation.IMPACT)
                if (impact == Impact.HIGH) {
                    add(Limitation.KNEE)
                    add(Limitation.ANKLE)
                }
            }
            if (category == "Pernas" || muscleText.contains("quadríceps") || muscleText.contains("glúteos")) add(Limitation.KNEE)
            if (category == "Core" || category == "Costas" || muscleText.contains("lombar")) add(Limitation.BACK)
            if (muscleText.contains("ombros") || muscleText.contains("tríceps") || muscleText.contains("serrátil")) {
                add(Limitation.WRIST)
                add(Limitation.SHOULDER)
            }
        }
        return Exercise(id, name, instructions, category, difficulty, impact, muscles.toList(), restrictions)
    }
}

