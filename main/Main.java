package main;

import java.time.*;
import java.time.format.*;
import java.util.Scanner;

import carga.*;
import centro.*;
import equipamentos.*;
import excessoes.*;
import usuarios.*;

public class Main {

    private static Scanner teclado = new Scanner(System.in);
    private static CentroRecursos centro = new CentroRecursos();
    // STRICT rejeita datas que não existem (ex.: 31/02/2026); no modo STRICT o ano usa "uuuu"
    private static DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {

        int opcao = -1;

        while (opcao != 11) {
            exibirMenu();
            opcao = lerInteiro();

            if (opcao == 11) {
                System.out.println("Encerrando o sistema...");
            } else {
                executarOpcao(opcao);
            }
        }

        teclado.close();
    }

    public static void exibirMenu() {
        System.out.println("\n===== CENTRO DE RECURSOS =====");
        System.out.println("1 - Cadastro");
        System.out.println("2 - Realizar empréstimo");
        System.out.println("3 - Registrar devolução");
        System.out.println("4 - Enviar equipamento para manutenção");
        System.out.println("5 - Encerrar manutenção");
        System.out.println("6 - Consultas");
        System.out.println("7 - Operações com bateria");
        System.out.println("8 - Alterar departamento do professor");
        System.out.println("9 - Consultar/alterar prazos de empréstimo");
        System.out.println("10 - Consultar/alterar limites de usuários");
        System.out.println("11 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    public static void executarOpcao(int opcao) {
        switch (opcao) {
            case 1: menuCadastro(); break;
            case 2: realizarEmprestimo(); break;
            case 3: registrarDevolucao(); break;
            case 4: enviarManutencao(); break;
            case 5: encerrarManutencao(); break;
            case 6: menuConsultas(); break;
            case 7: menuBateria(); break;
            case 8: alterarDepartamento(); break;
            case 9: menuPrazos(); break;
            case 10: menuLimites(); break;
            default: System.out.println("Opção inválida.");
        }
    }

    // ===================== CADASTRO =====================

    public static void menuCadastro() {

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== CADASTRO =====");
            System.out.println("1 - Cadastrar aluno");
            System.out.println("2 - Cadastrar professor");
            System.out.println("3 - Cadastrar notebook");
            System.out.println("4 - Cadastrar projetor");
            System.out.println("5 - Cadastrar câmera digital");
            System.out.println("6 - Cadastrar bateria portátil");
            System.out.println("7 - Ativar/inativar usuário");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1: cadastrarAluno(); break;
                case 2: cadastrarProfessor(); break;
                case 3: cadastrarNotebook(); break;
                case 4: cadastrarProjetor(); break;
                case 5: cadastrarCamera(); break;
                case 6: cadastrarBateria(); break;
                case 7: alterarSituacaoUsuario(); break;
                case 0: break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    public static void cadastrarAluno() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String nome = lerTexto("Nome: ");
                String matricula = lerTexto("Matrícula: ");

                Estudante aluno = new Estudante(nome, matricula);
                centro.cadastUsuario(aluno);

                System.out.println("Aluno cadastrado com sucesso!");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void cadastrarProfessor() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String nome = lerTexto("Nome: ");
                String matricula = lerTexto("Matrícula: ");

                Professor professor = new Professor(nome, matricula);
                centro.cadastUsuario(professor);

                System.out.println("Professor cadastrado com sucesso!");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void cadastrarNotebook() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double patrimonio = lerDouble("Código de patrimônio: ");
                String nome = lerTexto("Nome: ");
                String marca = lerTexto("Marca: ");
                String modelo = lerTexto("Modelo: ");
                double carga = lerPercentual("Carga inicial (%): ");

                Notebook notebook = new Notebook(patrimonio, nome, marca, modelo, carga);
                centro.cadastEquipa(notebook);

                System.out.println("Notebook cadastrado com sucesso!");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void cadastrarProjetor() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double patrimonio = lerDouble("Código de patrimônio: ");
                String nome = lerTexto("Nome: ");
                String marca = lerTexto("Marca: ");
                String modelo = lerTexto("Modelo: ");
                boolean hdmi = lerSimNao("Tem cabo HDMI? (s/n): ");

                Projetor projetor = new Projetor(patrimonio, nome, marca, modelo, hdmi);
                centro.cadastEquipa(projetor);

                System.out.println("Projetor cadastrado com sucesso!");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void cadastrarCamera() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double patrimonio = lerDouble("Código de patrimônio: ");
                String nome = lerTexto("Nome: ");
                String marca = lerTexto("Marca: ");
                String modelo = lerTexto("Modelo: ");
                double carga = lerPercentual("Carga inicial (%): ");
                boolean cartao = lerSimNao("Tem cartão de memória instalado? (s/n): ");

                CameraDigital camera = new CameraDigital(patrimonio, nome, marca, modelo, carga, cartao);
                centro.cadastEquipa(camera);

                System.out.println("Câmera cadastrada com sucesso!");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void cadastrarBateria() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String codigo = lerTexto("Código da bateria: ");
                double carga = lerPercentual("Carga inicial (%): ");

                BateriaPortatil bateria = new BateriaPortatil(codigo, carga);
                centro.cadastBateria(bateria);

                System.out.println("Bateria criada: " + bateria.cCodigo());
                System.out.println("Carga atual: " + bateria.cCarga() + "%");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void alterarSituacaoUsuario() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do usuário: ");
                Usuario usuario = centro.locaUsuario(matricula);

                usuario.alterarSituacao(); // alterna entre ativa e inativa

                if (usuario.isSituacaoCadastral()) {
                    System.out.println("Cadastro ativado.");
                } else {
                    System.out.println("Cadastro inativado.");
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    // ===================== EMPRÉSTIMO, DEVOLUÇÃO E MANUTENÇÃO =====================

    public static void realizarEmprestimo() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do usuário: ");
                double codigo = lerDouble("Código do equipamento: ");
                LocalDate data = lerData("Data da retirada (dd/MM/aaaa, Enter = hoje): ");

                Emprestimo emprestimo = centro.cadastEmprest(matricula, codigo, data);

                System.out.println("Empréstimo registrado com sucesso!");
                System.out.println("Devolução prevista: " + emprestimo.cDevolucaoPrev().format(formato));
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void registrarDevolucao() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double codigo = lerDouble("Código do equipamento: ");
                Equipamento equipamento = centro.locaEquipa(codigo);

                LocalDate data = lerData("Data da devolução (dd/MM/aaaa, Enter = hoje): ");
                boolean reparo = lerSimNao("Precisa de reparo? (s/n): ");

                // projetor não tem carga, então o percentual fica nulo
                Double percentual = null;
                if (equipamento instanceof Carregavel) {
                    percentual = lerPercentual("Percentual de carga na devolução (%): ");
                }

                int atraso = centro.registDevo(codigo, data, reparo, percentual);

                System.out.println("Devolução registrada com sucesso!");
                if (atraso > 0) {
                    System.out.println("Houve atraso de " + atraso + " dia(s).");
                } else {
                    System.out.println("Devolvido dentro do prazo (sem atraso).");
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void enviarManutencao() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double codigo = lerDouble("Código do equipamento: ");

                centro.enviarManun(codigo);

                System.out.println("Equipamento enviado para manutenção.");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void encerrarManutencao() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double codigo = lerDouble("Código do equipamento: ");

                centro.retirarManun(codigo);

                System.out.println("Manutenção encerrada. Equipamento disponível.");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    // ===================== CONSULTAS =====================

    public static void menuConsultas() {

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== CONSULTAS =====");
            System.out.println("1 - Quantidade de empréstimos em aberto de um usuário");
            System.out.println("2 - Buscar empréstimo em aberto (usuário + equipamento)");
            System.out.println("3 - Dados de um equipamento");
            System.out.println("4 - Dados de um usuário");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1: consultarQuantidadeEmprestimos(); break;
                case 2: buscarEmprestimo(); break;
                case 3: consultarEquipamento(); break;
                case 4: consultarUsuario(); break;
                case 0: break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    public static void consultarQuantidadeEmprestimos() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do usuário: ");
                int total = centro.cEmprestAberto(matricula);
                System.out.println("Empréstimos em aberto: " + total);
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void buscarEmprestimo() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do usuário: ");
                double codigo = lerDouble("Código do equipamento: ");

                Emprestimo e = centro.locaEmprest(matricula, codigo);

                System.out.println("Empréstimo em aberto encontrado:");
                System.out.println("Usuário: " + e.cUsuarioEmprest().getNome());
                System.out.println("Equipamento: " + e.cEquipaEmprest().getNome());
                System.out.println("Retirada: " + e.cDataRetirada().format(formato));
                System.out.println("Devolução prevista: " + e.cDevolucaoPrev().format(formato));
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void consultarEquipamento() {
        boolean repetir;
        do {
            repetir = false;
            try {
                double codigo = lerDouble("Código do equipamento: ");
                Equipamento e = centro.locaEquipa(codigo);

                System.out.println("Patrimônio: " + e.getPatrimonio());
                System.out.println("Nome: " + e.getNome());
                System.out.println("Marca: " + e.getMarca());
                System.out.println("Modelo: " + e.getModelo());
                System.out.println("Situação: " + e.getSituacao());
                System.out.println("Prazo de empréstimo: " + e.getPrazo() + " dia(s)");

                if (e instanceof Carregavel) {
                    System.out.println("Carga: " + ((Carregavel) e).cCarga() + "%");
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void consultarUsuario() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do usuário: ");
                Usuario u = centro.locaUsuario(matricula);

                System.out.println("Nome: " + u.getNome());
                System.out.println("Matrícula: " + u.getMatricula());
                if (u.isSituacaoCadastral()) {
                    System.out.println("Situação: ativa");
                } else {
                    System.out.println("Situação: inativa");
                }
                System.out.println("Última atualização da situação: " + u.getDataUltimaAtualizacao().format(formato));
                System.out.println("Limite de empréstimos: " + u.getLimiteEmprestimo());

                if (u instanceof Professor) {
                    System.out.println("Departamento: " + ((Professor) u).getDepartamento());
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    // ===================== BATERIA =====================

    public static void menuBateria() {

        // o item pode ser um notebook/câmera (código de patrimônio) ou uma bateria portátil (código próprio)
        boolean ehBateria = false;
        double patrimonio = 0;
        String codigoBateria = "";
        boolean encontrou = false;

        while (!encontrou) {
            System.out.println("\n1 - Notebook ou câmera digital (código de patrimônio)");
            System.out.println("2 - Bateria portátil (código próprio)");
            System.out.println("0 - Voltar");
            int tipo = lerInteiro("Tipo de item: ");

            try {
                if (tipo == 1) {
                    ehBateria = false;
                    patrimonio = lerDouble("Código de patrimônio: ");
                    centro.cCargaEquipamento(patrimonio); // dá erro se não existir ou for projetor
                    encontrou = true;
                } else if (tipo == 2) {
                    ehBateria = true;
                    codigoBateria = lerTexto("Código da bateria: ");
                    centro.locaBateria(codigoBateria); // dá erro se não existir
                    encontrou = true;
                } else if (tipo == 0) {
                    return;
                } else {
                    System.out.println("Opção inválida.");
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                if (!tentarNovamente()) {
                    return;
                }
            }
        }

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== OPERAÇÕES COM BATERIA =====");
            System.out.println("1 - Consultar carga");
            System.out.println("2 - Consultar tempo para carga completa");
            System.out.println("3 - Carregar por tempo");
            System.out.println("4 - Alterar percentual de carga");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1: consultarCarga(ehBateria, patrimonio, codigoBateria); break;
                case 2: consultarTempoCarga(ehBateria, patrimonio, codigoBateria); break;
                case 3: carregarPorTempo(ehBateria, patrimonio, codigoBateria); break;
                case 4: alterarCargaPercentual(ehBateria, patrimonio, codigoBateria); break;
                case 0: break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    public static void consultarCarga(boolean ehBateria, double patrimonio, String codigoBateria) {
        try {
            double carga;
            if (ehBateria) {
                carga = centro.cCargaBateria(codigoBateria);
            } else {
                carga = centro.cCargaEquipamento(patrimonio);
            }
            System.out.println("Carga atual: " + carga + "%");
        } catch (CentroRecursosException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void consultarTempoCarga(boolean ehBateria, double patrimonio, String codigoBateria) {
        try {
            int minutos;
            if (ehBateria) {
                minutos = centro.cTempoCargaBateria(codigoBateria);
            } else {
                minutos = centro.cTempoCargaEquipamento(patrimonio);
            }
            System.out.println("Tempo mínimo para 100%: " + minutos + " minuto(s)");
        } catch (CentroRecursosException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public static void carregarPorTempo(boolean ehBateria, double patrimonio, String codigoBateria) {
        boolean repetir;
        do {
            repetir = false;
            try {
                int minutos = lerInteiro("Tempo de carregamento (minutos): ");
                double carga;

                if (ehBateria) {
                    centro.chargeBateriaPorTempo(codigoBateria, minutos);
                    carga = centro.cCargaBateria(codigoBateria);
                } else {
                    centro.carregarEquipamentoPorTempo(patrimonio, minutos);
                    carga = centro.cCargaEquipamento(patrimonio);
                }

                System.out.println("Carga atual: " + carga + "%");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void alterarCargaPercentual(boolean ehBateria, double patrimonio, String codigoBateria) {
        boolean repetir;
        do {
            repetir = false;
            try {
                double percentual = lerPercentual("Novo percentual de carga (%): ");
                double carga;

                if (ehBateria) {
                    centro.altCargaBateria(codigoBateria, percentual);
                    carga = centro.cCargaBateria(codigoBateria);
                } else {
                    centro.altCargaEquipamento(patrimonio, percentual);
                    carga = centro.cCargaEquipamento(patrimonio);
                }

                System.out.println("Carga atual: " + carga + "%");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    // ===================== PROFESSOR, PRAZOS E LIMITES =====================

    public static void alterarDepartamento() {
        boolean repetir;
        do {
            repetir = false;
            try {
                String matricula = lerTexto("Matrícula do professor: ");
                Usuario usuario = centro.locaUsuario(matricula);

                if (usuario instanceof Professor) {
                    String departamento = lerTexto("Novo departamento: ");
                    centro.altDepartamentoProfessor(matricula, departamento);
                    System.out.println("Departamento atualizado.");
                } else {
                    System.out.println("A operação não pode ser realizada: o usuário é estudante.");
                }
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void menuPrazos() {

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== PRAZOS DE EMPRÉSTIMO =====");
            System.out.println("1 - Consultar prazos");
            System.out.println("2 - Alterar prazo");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1: consultarPrazos(); break;
                case 2: alterarPrazo(); break;
                case 0: break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    public static void consultarPrazos() {
        System.out.println("Notebook: " + Notebook.consultarPrazo() + " dia(s)");
        System.out.println("Projetor: " + Projetor.consultarPrazo() + " dia(s)");
        System.out.println("Câmera digital: " + CameraDigital.consultarPrazo() + " dia(s)");
    }

    public static void alterarPrazo() {
        boolean repetir;
        do {
            repetir = false;
            try {
                System.out.println("1 - Notebook | 2 - Projetor | 3 - Câmera digital");
                int tipo = lerInteiro("Tipo de equipamento: ");

                if (tipo < 1 || tipo > 3) {
                    throw new CentroRecursosException("Tipo de equipamento inválido.");
                }

                int novoPrazo = lerInteiro("Novo prazo (dias): ");

                if (tipo == 1) {
                    Notebook.alterarPrazo(novoPrazo);
                } else if (tipo == 2) {
                    Projetor.alterarPrazo(novoPrazo);
                } else {
                    CameraDigital.alterarPrazo(novoPrazo);
                }

                System.out.println("Prazo atualizado.");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    public static void menuLimites() {

        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n===== LIMITES DE EMPRÉSTIMOS =====");
            System.out.println("1 - Consultar limites");
            System.out.println("2 - Alterar limite");
            System.out.println("0 - Voltar");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1: consultarLimites(); break;
                case 2: alterarLimite(); break;
                case 0: break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    public static void consultarLimites() {
        System.out.println("Estudantes: " + Estudante.getLimiteAtual());
        System.out.println("Professores: " + Professor.getLimiteAtual());
    }

    public static void alterarLimite() {
        boolean repetir;
        do {
            repetir = false;
            try {
                System.out.println("1 - Estudante | 2 - Professor");
                int tipo = lerInteiro("Tipo de usuário: ");

                if (tipo != 1 && tipo != 2) {
                    throw new CentroRecursosException("Tipo de usuário inválido.");
                }

                int novoLimite = lerInteiro("Novo limite: ");

                if (tipo == 1) {
                    Estudante.alterarLimite(novoLimite);
                } else {
                    Professor.alterarLimite(novoLimite);
                }

                System.out.println("Limite atualizado.");
            } catch (CentroRecursosException e) {
                System.out.println("Erro: " + e.getMessage());
                repetir = tentarNovamente();
            }
        } while (repetir);
    }

    // ===================== MÉTODOS DE LEITURA =====================

    // depois de um erro, pergunta se o atendente quer corrigir e tentar de novo
    public static boolean tentarNovamente() {
        return lerSimNao("Deseja tentar novamente? (s/n): ");
    }

    public static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return teclado.nextLine();
    }

    public static boolean lerSimNao(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String resposta = teclado.nextLine().trim().toLowerCase();

            if (resposta.equals("s")) {
                return true;
            }
            if (resposta.equals("n")) {
                return false;
            }
            System.out.println("Responda com 's' ou 'n'.");
        }
    }

    public static LocalDate lerData(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = teclado.nextLine().trim();

            if (texto.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(texto, formato);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/MM/aaaa.");
            }
        }
    }

    // repete a pergunta enquanto o percentual estiver fora do intervalo de 0 a 100
    public static double lerPercentual(String mensagem) {
        double valor = -1;

        while (valor < 0 || valor > 100) {
            valor = lerDouble(mensagem);

            if (valor < 0 || valor > 100) {
                System.out.println("O percentual deve estar entre 0 e 100.");
            }
        }
        return valor;
    }

    public static int lerInteiro(String mensagem) {
        System.out.print(mensagem);
        return lerInteiro();
    }

    public static double lerDouble(String mensagem) {
        System.out.print(mensagem);
        return lerDouble();
    }

    public static int lerInteiro() {
        while (true) {
            try {
                return Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Digite um número inteiro válido: ");
            }
        }
    }

    public static double lerDouble() {
        while (true) {
            try {
                double valor = Double.parseDouble(teclado.nextLine().trim().replace(",", "."));

                if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                    throw new NumberFormatException();
                }
                return valor;
            } catch (NumberFormatException e) {
                System.out.print("Digite um número válido: ");
            }
        }
    }
}
