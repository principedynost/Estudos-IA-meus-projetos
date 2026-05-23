package com.mycompany.itapeviconecta;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;




// --- CLASSE PRINCIPAL ---
public class ItapeviConecta {
    private static final String ARQUIVO_DADOS = "events.data";
    private static ArrayList<Evento> bancoEventos = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        carregarDados();
        
        // --- FIRULAS VISUAIS DE ABERTURA ---
        System.out.println("===============================================================");
        System.out.println("      SISTEMA DE GESTAO DE EVENTOS - ITAPEVI CONECTA v2.0      ");
        System.out.println("===============================================================");
        
        Usuario user = realizarCadastro();
        verificarNotificacoes(user);
        
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n--- MENU DE NAVEGACAO ---");
            System.out.println("1 - Consultar eventos (Ordem cronologica e Status)");
            System.out.println("2 - Cadastrar novo evento na cidade");
            System.out.println("3 - Confirmar presenca em evento");
            System.out.println("4 - Gerenciar minhas participacoes (Cancelar)");
            System.out.println("0 - Sair do sistema");
            System.out.print("Escolha uma opcao: ");
            
            if (scanner.hasNextInt()) {
                opcao = scanner.nextInt();
                scanner.nextLine(); // Limpar buffer
            } else {
                scanner.next(); // Limpar entrada inválida
                System.out.println("[ERRO] Digite um numero valido.");
                continue;
            }

            switch (opcao) {
                case 1 -> listarEventos();
                case 2 -> cadastrarEvento();
                case 3 -> confirmarPresenca();
                case 4 -> gerenciarCancelamento();
                case 0 -> System.out.println("\nEncerrando sistema. Ate logo, " + user.nome + "!");
                default -> System.out.println("Opcao invalida. Tente novamente.");
            }
        }
    }

    private static Usuario realizarCadastro() {
        Usuario u = new Usuario();
        System.out.println("\n[SISTEMA] Identificacao do Cidadao (Minimo 3 atributos exigidos, 5 aplicados):");
        System.out.print("Nome Completo: "); u.nome = scanner.nextLine();
        System.out.print("Data de Nascimento: "); u.dataNascimento = scanner.nextLine();
        System.out.print("Email: "); u.email = scanner.nextLine();
        System.out.print("Telefone: "); u.telefone = scanner.nextLine();
        System.out.print("CPF: "); u.cpf = scanner.nextLine();
        return u;
    }

    private static void verificarNotificacoes(Usuario u) {
        System.out.println("\n---------------------------------------------------------------");
        System.out.println("SISTEMA DE NOTIFICACOES PARA " + u.nome.toUpperCase());
        LocalDateTime agora = LocalDateTime.now();
        boolean temEventoAgora = false;
        
        for (Evento e : bancoEventos) {
            LocalDateTime dt = e.getHorarioFormatado();
            // Notifica se o evento for hoje e estiver dentro da janela de 4 horas
            if (dt.toLocalDate().isEqual(agora.toLocalDate()) && dt.isAfter(agora.minusHours(4)) && dt.isBefore(agora.plusHours(2))) {
                System.out.println(">>> ALERTA DE EVENTO ACONTECENDO HOJE: " + e.nome + " em " + e.endereco);
                temEventoAgora = true;
            }
        }
        if (!temEventoAgora) {
            System.out.println(">>> Nenhuma notificacao de evento ocorrendo neste exato momento.");
        }
        System.out.println("---------------------------------------------------------------");
    }

    private static void listarEventos() {
        if (bancoEventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado ainda.");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        bancoEventos.sort(Comparator.comparing(Evento::getHorarioFormatado));
        
        System.out.println("\n--- EVENTOS EM ITAPEVI (ORDENADOS POR DATA) ---");
        for (int i = 0; i < bancoEventos.size(); i++) {
            Evento e = bancoEventos.get(i);
            LocalDateTime dt = e.getHorarioFormatado();
            
            String status = "[AGENDADO]";
            if (dt.isBefore(agora.minusHours(4))) {
                status = "[JÁ OCORREU]";
            } else if (dt.isBefore(agora.plusHours(1)) && dt.isAfter(agora.minusHours(4))) {
                status = "[OCORRENDO NO MOMENTO]";
            }

            System.out.printf("%d. %s %s\n", i, e.nome, status);
            System.out.println("   Categoria: " + e.categoria + " | Data: " + e.horario);
            System.out.println("   Local: " + e.endereco);
            System.out.println("   Info: " + e.descricao);
            System.out.println("   Sua Presenca: " + (e.participando ? "CONFIRMADA" : "Nao confirmada"));
            System.out.println("   ------------------------------------------------");
        }
    }

    private static void cadastrarEvento() {
        Evento e = new Evento();
        System.out.println("\n--- NOVO EVENTO ---");
        System.out.print("Nome do evento: "); e.nome = scanner.nextLine();
        System.out.print("Endereco (Rua/Numero/Bairro): "); e.endereco = scanner.nextLine();
        
        // Delimitando as categorias conforme exigência
        int catOpcao = 0;
        do {
            System.out.println("Selecione a categoria:");
            System.out.println("1 - Festas");
            System.out.println("2 - Eventos Esportivos");
            System.out.println("3 - Shows");
            System.out.println("4 - Educacao / Cultura");
            System.out.println("5 - Outros");
            System.out.print("Opcao: ");
            if (scanner.hasNextInt()) {
                catOpcao = scanner.nextInt();
                scanner.nextLine();
            } else {
                scanner.next();
            }
        } while (catOpcao < 1 || catOpcao > 5);

        switch(catOpcao) {
            case 1 -> e.categoria = "Festas";
            case 2 -> e.categoria = "Eventos Esportivos";
            case 3 -> e.categoria = "Shows";
            case 4 -> e.categoria = "Educacao / Cultura";
            case 5 -> e.categoria = "Outros";
        }

        System.out.print("Data (dd/MM/yyyy HH:mm): "); e.horario = scanner.nextLine();
        System.out.print("Descricao: "); e.descricao = scanner.nextLine();
        
        bancoEventos.add(e);
        salvarDados();
        System.out.println("[Sucesso] Evento gravado!");
    }

    private static void confirmarPresenca() {
        listarEventos();
        System.out.print("Digite o numero (ID) do evento para participar: ");
        int id = scanner.nextInt();
        if(id >= 0 && id < bancoEventos.size()) {
            bancoEventos.get(id).participando = true;
            salvarDados();
            System.out.println("[Sucesso] Presenca confirmada no evento: " + bancoEventos.get(id).nome);
        } else {
            System.out.println("[ERRO] Evento nao localizado.");
        }
    }

    private static void gerenciarCancelamento() {
        System.out.println("\n--- SEUS EVENTOS (CANCELAMENTO) ---");
        boolean temPresenca = false;
        for (int i = 0; i < bancoEventos.size(); i++) {
            if (bancoEventos.get(i).participando) {
                System.out.println(i + " - " + bancoEventos.get(i).nome);
                temPresenca = true;
            }
        }
        
        if (!temPresenca) {
            System.out.println("Voce nao possui eventos confirmados.");
            return;
        }

        System.out.print("ID para cancelar participacao: ");
        int id = scanner.nextInt();
        if(id >= 0 && id < bancoEventos.size() && bancoEventos.get(id).participando) {
            bancoEventos.get(id).participando = false;
            salvarDados();
            System.out.println("[Sucesso] Participacao removida.");
        } else {
            System.out.println("[ERRO] ID invalido ou evento nao confirmado.");
        }
    }

    private static void salvarDados() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARQUIVO_DADOS))) {
            for (Evento e : bancoEventos) pw.println(e.nome+";"+e.endereco+";"+e.categoria+";"+e.horario+";"+e.descricao+";"+e.participando);
        } catch (IOException e) { System.err.println("Erro ao salvar no arquivo events.data."); }
    }

    private static void carregarDados() {
        File f = new File(ARQUIVO_DADOS);
        if (!f.exists()) {
            // Criando 5 eventos automáticos com datas dinâmicas para validação do status
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            LocalDateTime hoje = LocalDateTime.now();

            bancoEventos.add(criarEventoPadrao("Feira Gastronomica", "Centro de Itapevi", "Festas", hoje.minusDays(2).format(fmt), "Feira com food trucks locais."));
            bancoEventos.add(criarEventoPadrao("Apresentacao Cultural", "Praca 18 de Fevereiro", "Shows", hoje.minusMinutes(30).format(fmt), "Apresentacao de artistas da regiao."));
            bancoEventos.add(criarEventoPadrao("Torneio de Futebol", "Arena Itapevi", "Eventos Esportivos", hoje.plusDays(3).format(fmt), "Campeonato entre bairros."));
            bancoEventos.add(criarEventoPadrao("Workshop de Inovacao", "Polo de Tecnologia", "Educacao / Cultura", hoje.plusDays(7).format(fmt), "Palestras sobre carreiras digitais."));
            bancoEventos.add(criarEventoPadrao("Encontro de Motociclistas", "Parque da Cidade", "Outros", hoje.plusDays(15).format(fmt), "Exposicao de motos customizadas e rock and roll."));
            salvarDados();
            return;
        }

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String[] d = sc.nextLine().split(";");
                if (d.length >= 6) {
                    Evento e = new Evento();
                    e.nome=d[0]; e.endereco=d[1]; e.categoria=d[2]; e.horario=d[3]; e.descricao=d[4]; e.participando=Boolean.parseBoolean(d[5]);
                    bancoEventos.add(e);
                }
            }
        } catch (FileNotFoundException e) { }
    }

    private static Evento criarEventoPadrao(String n, String end, String cat, String hor, String desc) {
        Evento e = new Evento();
        e.nome = n; e.endereco = end; e.categoria = cat; e.horario = hor; e.descricao = desc;
        return e;
    }
}