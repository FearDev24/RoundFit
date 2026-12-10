# AGENTS.md — Round Fit

## Escopo

Round Fit é um app Android offline em Kotlin e Jetpack Compose. Preserve o comportamento sem rede durante a sessão de treino e não adicione APIs pagas, assinaturas, analytics ou credenciais.

## Arquitetura

- `data`: catálogo local e modelos de exercícios.
- `domain`: regras puras do plano adaptativo e máquina de estados do treino.
- `audio`: geração local de WAV, efeitos de contagem e reprodução via AndroidX Media3.
- `ui`: telas Compose e tema visual.

Mantenha regras de progressão testáveis fora da UI. Qualquer alteração na máquina de estados deve incluir ou atualizar teste unitário.

## Licenciamento

- Não copie código de `SimpleHIIT`: o projeto é GPL-3.0-or-later.
- Não use os GIFs de `plataformafitness/exercises-library` sem autorização da Gym Visual.
- Não use animações pagas ou amostras de pré-visualização do RepDB.
- Preserve as atribuições de bibliotecas Apache/MIT e o crédito exigido pelo dataset quando um componente for incorporado.
- Antes de adicionar uma mídia, registre origem, licença individual e caminho no `PROJETO.md`.

## Verificação obrigatória

Antes de entregar uma atualização:

1. `gradlew.bat test`
2. `gradlew.bat assembleDebug`
3. procure credenciais, tokens, chaves e dados pessoais;
4. atualize `PROJETO.md` e o pacote em `PACOTES_REVISAO/`;
5. faça commit descritivo e push sem force push.

O pacote de revisão é descartável e está no `.gitignore`.

