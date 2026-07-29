package com.example.trabalhofinal.util

import com.example.trabalhofinal.data.model.ItemCompra
import com.example.trabalhofinal.data.model.ItemRefeicao
import com.example.trabalhofinal.data.model.MetasNutricionais
import com.example.trabalhofinal.data.model.Objetivo
import com.example.trabalhofinal.data.model.PerfilUsuario
import com.example.trabalhofinal.data.model.PlanoDiario
import com.example.trabalhofinal.data.model.PlanoSemanal
import com.example.trabalhofinal.data.model.Refeicao
import com.example.trabalhofinal.data.model.Sexo
import kotlin.math.roundToInt

object GeradorPlanoDieta {

    private val diasSemana = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

    /**
     * Calcula a Taxa Metabólica Basal com a fórmula de Mifflin-St Jeor,
     */
    private fun calcularTMB(perfil: PerfilUsuario): Double {
        val base = 10 * perfil.pesoKg + 6.25 * perfil.alturaCm - 5 * perfil.idade
        return if (perfil.sexo == Sexo.MASCULINO) base + 5 else base - 161
    }

    fun calcularMetas(perfil: PerfilUsuario): MetasNutricionais {
        val tmb = calcularTMB(perfil)
        val tdee = tmb * perfil.nivelAtividade.fator

        val caloriasAlvo = when (perfil.objetivo) {
            Objetivo.EMAGRECER -> tdee - 500      // déficit ~0,5kg de gordura/semana
            Objetivo.MANTER -> tdee
            Objetivo.GANHAR_MASSA -> tdee + 350   // superávit moderado (menos gordura ganha)
        }

        // Proteína por kg de peso corporal, varia com o objetivo
        val proteinaPorKg = when (perfil.objetivo) {
            Objetivo.EMAGRECER -> 2.2      // mais proteína ajuda a preservar massa magra no déficit
            Objetivo.MANTER -> 1.8
            Objetivo.GANHAR_MASSA -> 2.0
        }
        val proteinaG = perfil.pesoKg * proteinaPorKg
        val kcalProteina = proteinaG * 4

        // Gordura: 25% das calorias totais
        val kcalGordura = caloriasAlvo * 0.25
        val gorduraG = kcalGordura / 9

        // Carboidrato: o restante
        val kcalCarbo = caloriasAlvo - kcalProteina - kcalGordura
        val carboG = kcalCarbo / 4

        return MetasNutricionais(
            caloriasAlvo = caloriasAlvo.roundToInt(),
            proteinaG = proteinaG.roundToInt(),
            carboidratoG = carboG.roundToInt(),
            gorduraG = gorduraG.roundToInt()
        )
    }

    // % de calorias por refeição ao longo do dia
    private val distribuicaoRefeicoes = mapOf(
        "Café da manhã" to 0.25,
        "Almoço" to 0.35,
        "Lanche da tarde" to 0.15,
        "Jantar" to 0.25
    )

    fun gerarPlanoSemanal(perfil: PerfilUsuario): PlanoSemanal {
        val metas = calcularMetas(perfil)
        val dias = diasSemana.mapIndexed { index, dia ->
            gerarDia(dia, metas, index)
        }
        return PlanoSemanal(perfil, metas, dias)
    }

    /**
     * Gera as refeições de um dia distribuindo as metas de calorias/macros
     * entre café da manhã, almoço, lanche e jantar. Para variar a semana,
     * usa índices diferentes na base de alimentos a cada dia (rotação simples).
     */
    private fun gerarDia(dia: String, metas: MetasNutricionais, indiceDia: Int): PlanoDiario {
        val proteinasBase = RepositorioAlimentos.proteinas
        val carboidratosBase = RepositorioAlimentos.carboidratos
        val gordurasBase = RepositorioAlimentos.gorduras
        val vegetaisBase = RepositorioAlimentos.vegetais
        val frutasBase = RepositorioAlimentos.frutas

        val refeicoes = distribuicaoRefeicoes.entries.mapIndexed { i, (nomeRefeicao, percentual) ->
            val kcalRefeicao = metas.caloriasAlvo * percentual
            val proteinaRefeicao = metas.proteinaG * percentual
            val carboRefeicao = metas.carboidratoG * percentual
            val gorduraRefeicao = metas.gorduraG * percentual

            // Filtra alimentos adequados para o tipo de refeição (Dieta Brasileira)
            val ehCafeOuLanche = nomeRefeicao == "Café da manhã" || nomeRefeicao == "Lanche da tarde"
            
            val proteinas = if (ehCafeOuLanche) {
                // No café/lanche preferimos ovos ou whey
                proteinasBase.filter { it.nome.contains("Ovo") || it.nome.contains("Whey") }
            } else {
                // No almoço/jantar preferimos carnes e peixes
                proteinasBase.filter { !it.nome.contains("Whey") }
            }

            val carboidratos = if (ehCafeOuLanche) {
                // No café/lanche preferimos pão, aveia, tapioca, cuscuz
                carboidratosBase.filter { 
                    it.nome.contains("Pão") || it.nome.contains("Aveia") || 
                    it.nome.contains("Tapioca") || it.nome.contains("Cuscuz") 
                }
            } else {
                // No almoço/jantar preferimos arroz, feijão, batata, macarrão
                carboidratosBase.filter { 
                    it.nome.contains("Arroz") || it.nome.contains("Feijão") || 
                    it.nome.contains("Batata") || it.nome.contains("Macarrão") 
                }
            }

            val gorduras = gordurasBase
            val vegetais = vegetaisBase

            // Rotaciona os alimentos entre os dias para dar variedade na semana
            val fonteProteina = proteinas[(indiceDia + i) % proteinas.size]
            val fonteCarbo = carboidratos[(indiceDia + i) % carboidratos.size]
            val fonteGordura = gorduras[(indiceDia + i) % gorduras.size]
            val vegetal = vegetais[(indiceDia + i) % vegetais.size]

            val itens = mutableListOf<ItemRefeicao>()

            // Quantidade de proteína necessária para bater a meta de proteína da refeição
            val qtdProteina = (proteinaRefeicao / (fonteProteina.proteinaPor100g / 100))
                .coerceIn(30.0, 300.0)
            itens.add(ItemRefeicao(fonteProteina, qtdProteina))

            // Quantidade de carboidrato, descontando o pouco de carbo que a fonte de proteína já traz
            val carboJaObtido = fonteProteina.carboPor100g * qtdProteina / 100
            val carboRestante = (carboRefeicao - carboJaObtido).coerceAtLeast(0.0)
            val qtdCarbo = (carboRestante / (fonteCarbo.carboPor100g / 100)).coerceIn(20.0, 300.0)
            itens.add(ItemRefeicao(fonteCarbo, qtdCarbo))

            // Quantidade de gordura, descontando a gordura já presente nas fontes anteriores
            val gorduraJaObtida = (fonteProteina.gorduraPor100g * qtdProteina / 100) +
                    (fonteCarbo.gorduraPor100g * qtdCarbo / 100)
            val gorduraRestante = (gorduraRefeicao - gorduraJaObtida).coerceAtLeast(0.0)
            val qtdGordura = (gorduraRestante / (fonteGordura.gorduraPor100g / 100)).coerceIn(0.0, 40.0)
            if (qtdGordura > 2.0) itens.add(ItemRefeicao(fonteGordura, qtdGordura))

            // Vegetal fixo para fibra/micronutrientes (só almoço e jantar)
            if (nomeRefeicao == "Almoço" || nomeRefeicao == "Jantar") {
                itens.add(ItemRefeicao(vegetal, 100.0))
            }

            // Fruta só no café da manhã e no lanche
            if (nomeRefeicao == "Café da manhã" || nomeRefeicao == "Lanche da tarde") {
                val fruta = frutasBase[(indiceDia + i) % frutasBase.size]
                itens.add(ItemRefeicao(fruta, 120.0))
            }

            Refeicao(nomeRefeicao, itens)
        }

        return PlanoDiario(dia, refeicoes)
    }

    /**
     * Soma todos os alimentos usados na semana inteira e devolve a lista de compras
     * agrupada por alimento (e já convertida para uma unidade mais prática quando dá).
     */
    fun gerarListaDeCompras(plano: PlanoSemanal): List<ItemCompra> {
        val somaPorAlimento = mutableMapOf<String, Pair<Double, String>>() // nome -> (gramas, categoria)

        plano.dias.forEach { dia ->
            dia.refeicoes.forEach { refeicao ->
                refeicao.itens.forEach { item ->
                    val atual = somaPorAlimento[item.alimento.nome]
                    val novaQtd = (atual?.first ?: 0.0) + item.quantidadeG
                    somaPorAlimento[item.alimento.nome] = novaQtd to item.alimento.categoria
                }
            }
        }

        return somaPorAlimento.map { (nome, valor) ->
            ItemCompra(nome, valor.first, valor.second)
        }.sortedBy { it.categoria }
    }
}
