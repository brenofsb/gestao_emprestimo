# gestao_emprestimo

**Disciplina:** POO - Programação Orientada a Objetos  
**Semestre:** 2º

## Visão geral
Aplicação de console em Java para gerenciar o empréstimo de equipamentos de um centro de recursos (notebooks, projetores e câmeras digitais) a estudantes e professores. O atendente usa menus para cadastrar usuários e equipamentos, registrar empréstimos e devoluções, enviar equipamentos para manutenção e controlar a carga de baterias.

## Objetivo
Praticar modelagem orientada a objetos em um sistema com vários pacotes: classes abstratas, herança, interfaces, polimorfismo, enum, exceção personalizada e membros estáticos.

## Funcionalidades
- Cadastrar estudantes, professores, notebooks, projetores, câmeras digitais e baterias portáteis
- Ativar e inativar o cadastro de usuários
- Registrar empréstimos com data de retirada e calcular a devolução prevista
- Registrar devoluções, informando atraso, necessidade de reparo e carga restante
- Enviar equipamentos para manutenção e encerrar a manutenção
- Consultar empréstimos em aberto, dados de equipamentos e dados de usuários
- Consultar a carga, calcular o tempo para carga completa e carregar notebooks, câmeras e baterias
- Alterar o departamento de professores
- Consultar e alterar os prazos de empréstimo por tipo de equipamento
- Consultar e alterar o limite de empréstimos por tipo de usuário

## Regras de negócio
**Usuários**

| Tipo | Limite de empréstimos em aberto | Observação |
|---|---|---|
| Estudante | 2 | — |
| Professor | 3 | Departamento padrão: "Departamento de Ensino e Extensão" |

- Nome e matrícula não podem ser vazios, e a matrícula é única.
- Usuário com cadastro inativo não pode pegar equipamentos emprestados.
- Os limites só podem ser alterados para um valor **maior** que o atual.

**Equipamentos**

| Tipo | Prazo | Condições para emprestar | Carga |
|---|---|---|---|
| Notebook | 7 dias | Carga de pelo menos 40% | +1% a cada 2 minutos |
| Projetor | 2 dias | Ter cabo HDMI | — |
| Câmera digital | 3 dias | Carga de pelo menos 60% e cartão de memória instalado | +3% a cada 2 minutos |

- O código de patrimônio deve ser positivo e único. Ele não pode coincidir com o código de uma bateria portátil.
- Situações possíveis: `DISPONIVEL`, `EMPRESTADO` e `EM_MANUTENCAO`.
- Só equipamentos disponíveis podem ser emprestados; só equipamentos disponíveis podem ir para manutenção; só emprestados podem ser devolvidos.
- Os prazos são por tipo e valem para todo o tipo. Empréstimos já abertos mantêm a data prevista calculada na retirada.

**Empréstimos e devoluções**
- Devolução prevista = data de retirada + prazo do equipamento.
- A devolução não pode ser anterior à retirada; o atraso é a diferença em dias após a data prevista.
- Na devolução de notebook ou câmera, informa-se o percentual de carga (0 a 100). Projetores não recebem percentual.
- Se o equipamento precisar de reparo, ele vai direto para `EM_MANUTENCAO`; caso contrário, volta a `DISPONIVEL`.
- Datas usam o formato `dd/MM/aaaa`, com validação estrita; Enter usa a data de hoje.

**Baterias portáteis**
- Têm código próprio (texto único) e carga de 0 a 100%.
- Recarregam 5% a cada 2 minutos completos.

## Tecnologias e conceitos
- Java 11 ou superior
- Pacotes (`main`, `carga`, `centro`, `equipamentos`, `excessoes`, `usuarios`)
- Classes abstratas (`Equipamento`, `Usuario`) e herança
- Interface (`Carregavel`) e polimorfismo
- `enum` (`SITUACAO`)
- Exceção verificada personalizada (`CentroRecursosException`)
- Atributos e métodos `static` (prazos e limites)
- `List` / `ArrayList`
- `LocalDate` e `DateTimeFormatter`

## Arquivos
| Arquivo | Descrição |
|---|---|
| [`src/main/Main.java`](./src/main/Main.java) | Menus, leitura de dados e fluxo principal |
| [`src/centro/CentroRecursos.java`](./src/centro/CentroRecursos.java) | Regras do sistema: cadastros, empréstimos, devoluções, manutenção e baterias |
| [`src/centro/Emprestimo.java`](./src/centro/Emprestimo.java) | Dados de um empréstimo, datas e atraso |
| [`src/equipamentos/Equipamento.java`](./src/equipamentos/Equipamento.java) | Classe abstrata com situação e transições do equipamento |
| [`src/equipamentos/Notebook.java`](./src/equipamentos/Notebook.java) | Equipamento carregável com prazo de 7 dias |
| [`src/equipamentos/Projetor.java`](./src/equipamentos/Projetor.java) | Equipamento com exigência de HDMI |
| [`src/equipamentos/CameraDigital.java`](./src/equipamentos/CameraDigital.java) | Equipamento carregável com cartão de memória |
| [`src/equipamentos/SITUACAO.java`](./src/equipamentos/SITUACAO.java) | Enum com as situações do equipamento |
| [`src/carga/Carregavel.java`](./src/carga/Carregavel.java) | Interface para itens com carga |
| [`src/carga/BateriaPortatil.java`](./src/carga/BateriaPortatil.java) | Bateria portátil independente dos equipamentos |
| [`src/usuarios/Usuario.java`](./src/usuarios/Usuario.java) | Classe abstrata com dados e situação cadastral |
| [`src/usuarios/Estudante.java`](./src/usuarios/Estudante.java) | Usuário com limite de 2 empréstimos |
| [`src/usuarios/Professor.java`](./src/usuarios/Professor.java) | Usuário com departamento e limite de 3 empréstimos |
| [`src/excessoes/CentroRecursosException.java`](./src/excessoes/CentroRecursosException.java) | Exceção para operações recusadas |

## Como rodar

**Requisitos:** JDK 11 ou superior

1. Clone o repositório e acesse a pasta do projeto:
   ```bash
   git clone https://github.com/brenofsb/gestao_emprestimo.git
   cd gestao_emprestimo
   ```
2. Compile:
   ```bash
   javac -d out src/*/*.java
   ```
3. Execute:
   ```bash
   java -cp out main.Main
   ```

## Limitações conhecidas
- Os dados ficam só em memória; ao encerrar o programa, tudo é perdido.
- Em baterias portáteis, "Alterar percentual de carga" só aceita valores até a carga atual e, em seguida, recarrega a bateria até 100%. Em notebooks e câmeras, o mesmo menu define a carga diretamente.
- Limites de usuários não podem ser reduzidos depois de aumentados.
- O código de patrimônio é um `double`, então aceita valores com casas decimais.
- Nome, marca e modelo dos equipamentos não são validados contra texto vazio.
- Não há listagem geral nem histórico de empréstimos, só consultas pontuais.

## Colaboradores
- Breno Ferreira Santos Borges — [@brenofsb](https://github.com/brenofsb)
- Yan Barreto Guedes Vieira — [@Yan-Barreto](https://github.com/Yan-Barreto)
- Matheus Peixoto Souza — [@peixoto020](https://github.com/peixoto020)
- João Miguel de Jesus Santos — [@JMiguel1903](https://github.com/JMiguel1903)
