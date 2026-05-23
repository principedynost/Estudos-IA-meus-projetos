package com.mycompany.itapeviconecta;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
public class Evento {
    public String nome, endereco, categoria, horario, descricao;
    public boolean participando = false;
    public LocalDateTime getHorarioFormatado() {
        try {
            return LocalDateTime.parse(horario, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception e) {
            return LocalDateTime.now().minusYears(1);
        }
    }
}