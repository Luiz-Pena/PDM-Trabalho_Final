# Trabalho Final — Treino e Dieta

Aplicativo Android nativo, desenvolvido em **Kotlin**, para registrar treinos de musculação, acompanhar a execução de cada exercício e gerar um plano de dieta personalizado.

Projeto final da disciplina de **Programação para Dispositivos Móveis (PDM)** — UFU, 2026.

## Funcionalidades

### Treinos
- Criação de treinos com nome, duração, calorias estimadas e tempo de descanso.
- Busca de exercícios por nome e filtro por categoria (peito, costas, perna, ombro, braços, abdômen...).
- Cadastro de séries por exercício, com carga (kg) e repetições.
- Lista de treinos salvos com resumo de duração, volume total, nº de exercícios e nº de séries.
- Tela de detalhes com métricas do treino, carga máxima e 1RM estimado por exercício, além de ilustração de cada movimento.

### Execução do treino
- Acompanhamento do treino em andamento, com horário de início e horário ideal de término.
- Marcação das séries concluídas por exercício.
- Cronômetro de descanso entre as séries, com opção de pular.

### Plano de dieta
- Geração de dieta personalizada a partir do sexo, nível de atividade física e objetivo (emagrecer, manter peso ou ganhar massa).
- Metas diárias de calorias, proteínas, carboidratos e gorduras.
- Cardápio dividido por dia da semana e por refeição, com a quantidade de cada alimento.
- Lista de compras semanal gerada a partir do plano.

## Telas

### Treinos

<table>
  <tr>
    <td align="center"><img src="screenshots/01-meus-treinos.png" width="230"><br><sub>Meus treinos</sub></td>
    <td align="center"><img src="screenshots/02-novo-treino-exercicios.png" width="230"><br><sub>Novo treino: busca e filtro de exercícios</sub></td>
    <td align="center"><img src="screenshots/03-novo-treino-series.png" width="230"><br><sub>Novo treino: gerenciar séries</sub></td>
  </tr>
</table>

### Execução do treino

<table>
  <tr>
    <td align="center"><img src="screenshots/04-detalhes-treino.png" width="230"><br><sub>Detalhes do treino</sub></td>
    <td align="center"><img src="screenshots/05-executando-treino.png" width="230"><br><sub>Treino em execução</sub></td>
    <td align="center"><img src="screenshots/06-exercicio-series.png" width="230"><br><sub>Séries do exercício</sub></td>
    <td align="center"><img src="screenshots/07-descanso.png" width="230"><br><sub>Cronômetro de descanso</sub></td>
  </tr>
</table>

### Plano de dieta

<table>
  <tr>
    <td align="center"><img src="screenshots/08-dieta-formulario.png" width="230"><br><sub>Perfil e objetivo</sub></td>
    <td align="center"><img src="screenshots/09-dieta-diario.png" width="230"><br><sub>Plano diário</sub></td>
    <td align="center"><img src="screenshots/10-dieta-compras.png" width="230"><br><sub>Lista de compras semanal</sub></td>
  </tr>
</table>

## Tecnologias

- Kotlin
- Android Studio
- Gradle (Kotlin DSL)
- Jetpack Compose
- Room 
- Ktor
- Navigation 3
- View Model

## Como executar

1. Clone o repositório:
   ```bash
   git clone https://github.com/Luiz-Pena/PDM-Trabalho_Final.git
   ```
2. Abra a pasta no **Android Studio**.
3. Aguarde a sincronização do Gradle.
4. Rode o app em um emulador ou em um dispositivo Android (`Run > Run 'app'`).

## Autor

**Luiz Pena** — [GitHub](https://github.com/Luiz-Pena) · [LinkedIn](https://www.linkedin.com/in/luiz-pena-606ba42b8/)
