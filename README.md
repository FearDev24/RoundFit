# Round Fit

Round Fit é um treinador intervalado offline para exercícios com peso corporal. O primeiro incremento entrega um motor de rounds configurável, adaptação por prontidão/recuperação/esforço percebido, catálogo local em português brasileiro e áudio original sintetizado no dispositivo.

## Executar

1. Abra o diretório no Android Studio com JDK 17.
2. Execute `gradlew.bat test` para os testes unitários.
3. Execute `gradlew.bat assembleDebug` para gerar o APK de revisão.

Para retomar o contexto de engenharia local, execute `powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\resume-roundfit.ps1`. O índice do projeto usa `mcp-local-rag@0.23.5`, fica isolado em `FEARDEV_AGENT_FRAMEWORK/state/` e não altera a configuração global do Codex.

Para atualizar/avaliar o conhecimento local:

```powershell
powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\index-roundfit.ps1
powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\retrieve-roundfit.ps1 -Query "ProfileStore.kt selectedDays" -Mode auto
powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\benchmark-rag.ps1
powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\test-framework-reuse.ps1
```

O ciclo autorizado e limitado pode executar até duas tarefas sequenciais com `run-project-cycle.ps1 -MaxTasks 2`. Configuração, memória, corpus e estado são parametrizados por projeto; saúde, credenciais, bancos, caches, APKs e pacotes não entram no corpus.

O app não exige conta, API, backend ou conexão durante o treino. O catálogo foi incorporado como dados locais revisados; não há GIFs, animações pagas ou mídias de terceiros no APK.

## Decisões de integração

- Free Exercise DB foi usado como referência de catálogo e nomenclatura; as instruções exibidas no app foram reescritas e revisadas em português.
- SimpleHIIT, OpenHIIT e `interval-timer-app` serviram apenas como referências funcionais e arquiteturais. Nenhum código GPL foi incorporado.
- Media3 é usado para tocar o arquivo WAV original gerado localmente pelo app; os sinais de contagem são sintetizados com APIs nativas.
- Lottie e Rive permanecem avaliados, mas não são dependências do primeiro incremento: as animações do produto serão próprias e auditáveis.

Consulte [PROJETO.md](PROJETO.md) para a auditoria e as atribuições completas.

