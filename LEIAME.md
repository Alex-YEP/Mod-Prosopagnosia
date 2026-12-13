# Prosopagnosia (Minecraft 1.21.1, NeoForge, só cliente)

## O que o mod faz
- Troca o rosto de jogadores e aldeões por um rosto nítido, mas diferente a cada novo encontro (5 s sem ver a pessoa).
- Esconde as plaquinhas de nome e a lista do Tab.
- Olhando para alguém por 2 s, mostra um painel de pistas (roupa, item na mão, ocupação, postura).
- Mantém cabelo, roupa e tom de pele, que são pistas usadas na vida real.
- Tecla H liga/desliga, para comparar.
- `config/prosopagnosia-client.toml`: `affectSelf = true` inclui o seu próprio rosto.

## Como gerar o .jar
No computador (JDK 21 e Gradle 8.14): `gradle build`. O arquivo sai em `build/libs/`.

Sem instalar nada: envie o conteúdo desta pasta (inclusive `.github`) para um repositório no GitHub,
abra a aba Actions e baixe o artefato `mod` da execução.

Coloque o .jar na pasta `mods` de uma instalação NeoForge 21.1.

## Limites da simulação
A prosopagnosia varia muito de pessoa para pessoa. Isto é uma aproximação para sensibilização,
não uma ferramenta de diagnóstico. O chat continua mostrando nomes.
