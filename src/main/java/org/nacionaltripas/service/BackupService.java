package org.nacionaltripas.service;

import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.util.JpaUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupService {

    // Retorna o caminho completo do arquivo de backup criado
    public String fazerBackup() {
        Path pasta = Path.of("backups");
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            throw new NegocioException("Não foi possível criar a pasta de backups.");
        }

        String nomeArquivo = "backup_"
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".zip";
        Path destino = pasta.resolve(nomeArquivo).toAbsolutePath();

        EntityManager em = JpaUtil.criarEntityManager();
        try {
            em.unwrap(Session.class).doWork(conexao -> {
                try (Statement comando = conexao.createStatement()) {
                    comando.execute("BACKUP TO '" + destino.toString().replace("'", "''") + "'");
                }
            });
            return destino.toString();
        } catch (RuntimeException e) {
            throw new NegocioException("Falha ao gerar o backup: " + e.getMessage());
        } finally {
            em.close();
        }
    }
}