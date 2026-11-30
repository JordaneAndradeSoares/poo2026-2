# Professores vs Zumbiversitários 🧟‍♂️☕

Mini-jogo em Java + JavaFX inspirado em *Plants vs Zombies*, feito como trabalho prático de POO. O foco é aplicar herança, polimorfismo, interfaces e encapsulamento em um projeto completo, com interface gráfica, áudio e fases configuráveis.

## A ideia

Os **professores do curso** são as "plantas" e atiram **linguagens de programação** nos **zumbis**, alunos sobrecarregados de provas, trabalhos e TCC. O gramado vira um tabuleiro (5 fileiras) e o "sol" vira **café**: ele é a moeda do jogo, produzido pelas **cafeteiras** e gasto para colocar professores.

**Identidade:** humor de faculdade de computação. Cada professor tem uma linguagem e um poder que combinam com ela (Python é lento, então o tiro deixa o zumbi lento; JavaScript pega fogo; Verilog é uma bomba de FPGA), e os zumbis são tipos de aluno (calouro, vibe coder, viciado em celular, formando, doutorando).

## Como jogar

1. Escolha a fase com seus respectivos professores disponíveis.
2. Zumbis avançam pelas 5 fileiras, em ondas.
3. Posicione professores nos pisos gastando café; eles atacam sozinhos.
4. Cafeterias geram café para você instalar mais professores.
5. **Vitória:** sobreviver a todas as ondas. **Derrota:** um zumbi chegar à porta (algumas fases têm carrinhos de última chance).

**Progressão:** você começa só com o Daniel contra o Calouro. Vencer a fase *N* libera o professor *N* e um novo tipo de zumbi. Há uma fase final secreta, com o Doutorando como chefe.

## Personagens

| Professor | Linguagem | Poder |
|---|---|---|
| Daniel | C | Tiro básico |
| Thais | Go | A cada 4 tiros, o 4º paralisa o zumbi |
| Philipe | Python | Tiro que deixa o zumbi lento |
| Glaucia | JavaScript | Tiro de fogo que queima, em cone |
| Fabricio | Scala | Laser contínuo em 3 fileiras |
| Marcus | Matlab | Tanque: não atira, aguenta muito dano |
| Lucas | Skate | Corpo a corpo, mata na hora e recarrega devagar |
| Nacif | Verilog | Bomba 3x3 que explode após a animação |
| Cafeteira | ☕ | Produz café periodicamente |

| Zumbi | Característica |
|---|---|
| Calouro | Comum |
| Calouro Protegido / Blindado | Comum com cone / balde de ferro (mais vida) |
| Vibe Coder | Um pouco mais forte e rápido |
| Trote | Rápido, pula a primeira fileira |
| Viciado | Quebra o celular, fica rápido e estressado |
| Formando | Minitanque, resiste a efeitos de status |
| Doutorando | Chefe gigante: ocupa 3 fileiras e troca de linha |

## Conceitos de POO aplicados

- **Abstração e herança:** `Entidade` (vida e posição) é a base de `Professor`, `Zumbi` e `Cafeteira`. Cada professor e cada zumbi é uma subclasse concreta.
- **Polimorfismo:** o motor trata todos como `Professor` ou `Zumbi` e chama `criarTiro()`, `agir()`, `atira()` e `receberDano()`, que cada subclasse sobrescreve (ex.: `Viciado` muda de comportamento ao perder o celular; `Nacif` só explode se sobreviver à animação).
- **Interfaces:** `Instalavel` (custo e recarga, comum a professores e cafeteiras) e `ControladorTela` (injeta o gerenciador de telas nos controllers).
- **Encapsulamento:** atributos privados e validações nos construtores e setters (vida, dano, cadência e velocidade não aceitam valores inválidos).
- **Enums com fábrica:** `TipoPersonagem` e `TipoZumbi` sabem criar o objeto correspondente, e as fases só falam em tipos.
- **Composição:** `Fase` tem `Cronograma`, que tem `Onda`s; `GerenciadorDeJogo` junta fase, tabuleiro, zumbis e tiros.
- **Tiro configurável:** uma única classe `Tiro` serve a todos os professores. O que muda é velocidade, dano, sprite, som e um efeito (`Consumer<Zumbi>`) aplicado ao acertar.

## Arquitetura

```
com.poo2026_2
 ├── model/        regras do jogo (Entidade, Professor, Zumbi, Tiro, Tabuleiro, Fase, Cronograma, Progressao...)
 │   ├── utilizaveis/   professores e cafeteira
 │   ├── zumbis/        tipos de zumbi
 │   └── visuais/       constantes de aparência
 ├── controller/   telas (FXML + Controller) e GerenciadorDeTelas
 ├── view/         sprites animados, linha do tempo, cartões
 ├── audio/        AudioManager
 └── util/         leitor de JSON próprio, sem dependências (monta as fases do jogo)
```

- **Telas:** menu, extras/configurações, seleção de nível, jogo, e a fase final secreta. O `GerenciadorDeTelas` troca apenas o *root* de uma única `Scene`, o que mantém a tela cheia estável.
- **Fases em JSON:** `resources/niveis/niveis.json` define ondas (ou fluxo contínuo de zumbis), tipos e ritmo, o que facilita o balanceamento sem mexer no código.
- **Extras:** linha do tempo com velocidade 1x a 4x, tempestades aleatórias e progresso salvo no computador do jogador.

## Sons

Tudo passa pelo `AudioManager`, com cache de mídia e volumes separados para **música**, **efeitos** e **vozes** (mais opção de mudo).

- **Música:** tema do menu em loop e jingles de vitória.
- **Tiros:** um som por tipo de ataque (fogo, laser, pancada, tiros comuns).
- **Efeitos:** clique e hover de botão, contagem 3-2-1, explosão, trovão, carrinho, porta, digitação do terminal.
- **Vozes:** uma fala por professor, uma para a cafeteira e uma para quando o jogador for "demitido".

## Tecnologias

- Java 26, JavaFX 26 (controls, FXML, media) e Maven
- `AnimationTimer` para o loop principal e animação de sprites por frames
- Fonte Poppins

**Executar:**

```bash
mvn javafx:run
```

## Equipe

```
Gean Augusto Lino de Oliveira - 6578
Luiz Henrique Laudares - 6596
Thomaz Augusto Araújo Silva - 6577
Jordane Andrade Soares - 5106
Rafael de Matos Silva - 6575
Mateus Henrique Braz - 6594
Passur Caio Lélis Alves - 6590
```
