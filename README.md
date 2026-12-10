# Danilo Aura BoxPvP Mod (Fabric 1.20.1)

Viewmodel configuravel: posicao (X/Y/Z), rotacao (X/Y/Z) e tamanho do item,
separado para mao principal e secundaria. Menu em tempo real, config salva em arquivo.

- Abrir o menu: Right Shift (muda em Opcoes > Controles > Danilo Aura BoxPvP Mod)
- Config: .minecraft/config/boxpvp_viewmodel.json
- Requer: Fabric Loader 0.15+, Fabric API, Java 17

## Como compilar
1. Instale o JDK 17.
2. Abra a pasta no IntelliJ IDEA (Open > escolha build.gradle > Open as Project) e espere importar.
3. Rode a task `build` (Gradle > Tasks > build > build).
4. O mod fica em `build/libs/danilo-aura-boxpvp-mod-1.0.0.jar`. Coloque na pasta mods junto com a Fabric API.

Pela linha de comando (com Gradle 8.5 instalado): `gradle build`
