package com.example.trabalhofinal.util

import com.example.trabalhofinal.data.model.Alimento

/**
 * Base local de alimentos (valores nutricionais aproximados por 100g).
 * Serve para o app funcionar offline.
 */
object RepositorioAlimentos {

    // ---------- ALMOÇO / JANTAR ----------

    val proteinasPrincipais = listOf(
        Alimento("Peito de frango grelhado", "proteina", 165.0, 31.0, 0.0, 3.6),
        Alimento("Patinho moído", "proteina", 172.0, 26.0, 0.0, 7.0),
        Alimento("Tilápia grelhada", "proteina", 128.0, 26.0, 0.0, 2.7),
        Alimento("Carne de panela (acém)", "proteina", 215.0, 26.0, 0.0, 12.0)
    )

    val carboidratosPrincipais = listOf(
        Alimento("Arroz branco cozido", "carboidrato", 130.0, 2.7, 28.0, 0.3),
        Alimento("Batata doce cozida", "carboidrato", 86.0, 1.6, 20.0, 0.1),
        Alimento("Macarrão cozido", "carboidrato", 158.0, 5.8, 31.0, 0.9),
        Alimento("Arroz integral cozido", "carboidrato", 124.0, 2.6, 25.8, 1.0)
    )

    // Feijão entra como acompanhamento fixo do almoço/jantar (clássico do prato brasileiro)
    val feijao = Alimento("Feijão carioca cozido", "legume", 76.0, 4.8, 13.6, 0.5)

    val vegetais = listOf(
        Alimento("Brócolis cozido", "vegetal", 35.0, 2.4, 7.0, 0.4),
        Alimento("Salada verde (mix folhas)", "vegetal", 20.0, 1.5, 3.0, 0.2),
        Alimento("Cenoura", "vegetal", 41.0, 0.9, 10.0, 0.2),
        Alimento("Tomate", "vegetal", 18.0, 0.9, 3.9, 0.2)
    )

    // ---------- CAFÉ DA MANHÃ ----------

    val proteinasCafe = listOf(
        Alimento("Ovo mexido/cozido", "proteina", 155.0, 13.0, 1.1, 11.0),
        Alimento("Queijo minas frescal", "proteina", 264.0, 17.4, 3.0, 20.0),
        Alimento("Iogurte natural integral", "proteina", 61.0, 3.5, 4.7, 3.3)
    )

    val carboidratosCafe = listOf(
        Alimento("Pão francês", "carboidrato", 300.0, 8.0, 58.0, 3.1),
        Alimento("Tapioca (goma hidratada)", "carboidrato", 156.0, 0.2, 38.0, 0.0),
        Alimento("Aveia em flocos", "carboidrato", 389.0, 17.0, 66.0, 7.0),
        Alimento("Pão integral", "carboidrato", 247.0, 13.0, 41.0, 4.2),
        Alimento("Cuscuz de milho", "carboidrato", 112.0, 2.5, 25.0, 0.4)
    )

    // ---------- LANCHE DA TARDE ----------

    val proteinasLanche = listOf(
        Alimento("Iogurte natural integral", "proteina", 61.0, 3.5, 4.7, 3.3),
        Alimento("Whey protein (pó)", "proteina", 400.0, 80.0, 8.0, 6.0),
        Alimento("Queijo minas frescal", "proteina", 264.0, 17.4, 3.0, 20.0)
    )

    // ---------- GORDURAS (tempero, usado em pequena quantidade) ----------

    val gorduras = listOf(
        Alimento("Azeite de oliva", "gordura", 884.0, 0.0, 0.0, 100.0),
        Alimento("Pasta de amendoim", "gordura", 588.0, 25.0, 20.0, 50.0),
        Alimento("Abacate", "gordura", 160.0, 2.0, 8.5, 14.7),
        Alimento("Castanha do Pará", "gordura", 656.0, 14.0, 12.0, 66.0)
    )

    // ---------- FRUTAS (café da manhã e lanche) ----------

    val frutas = listOf(
        Alimento("Banana", "fruta", 89.0, 1.1, 23.0, 0.3),
        Alimento("Maçã", "fruta", 52.0, 0.3, 14.0, 0.2),
        Alimento("Mamão", "fruta", 43.0, 0.5, 11.0, 0.3),
        Alimento("Morango", "fruta", 32.0, 0.7, 7.7, 0.3),
        Alimento("Laranja", "fruta", 47.0, 0.9, 11.8, 0.1)
    )

    // Agrupadores para facilitar o uso no gerador
    val proteinas = (proteinasPrincipais + proteinasCafe + proteinasLanche).distinctBy { it.nome }
    val carboidratos = (carboidratosPrincipais + carboidratosCafe).distinctBy { it.nome }

    fun todos(): List<Alimento> =
        proteinasPrincipais + carboidratosPrincipais + listOf(feijao) + vegetais +
                proteinasCafe + carboidratosCafe + proteinasLanche + gorduras + frutas
}