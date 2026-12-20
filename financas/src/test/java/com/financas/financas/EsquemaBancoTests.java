package com.financas.financas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EsquemaBancoTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void criaAsTabelasBase() {
        List<String> tabelas = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'public'",
                String.class);

        assertThat(tabelas).contains("usuario", "conta", "categoria", "lancamento");
    }

    @Test
    void recusaLancamentoComValorZero() {
        Long usuarioId = jdbc.queryForObject(
                "insert into usuario (email, senha_hash) values ('teste@exemplo.com', 'hash') returning id",
                Long.class);
        Long contaId = jdbc.queryForObject(
                "insert into conta (usuario_id, nome, tipo, data_saldo_inicial) "
                        + "values (?, 'Conta teste', 'corrente', current_date) returning id",
                Long.class, usuarioId);
        Long categoriaId = jdbc.queryForObject(
                "insert into categoria (usuario_id, nome, natureza) "
                        + "values (?, 'Categoria teste', 'variavel') returning id",
                Long.class, usuarioId);

        DataIntegrityViolationException erro = assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.update(
                        "insert into lancamento (usuario_id, conta_id, categoria_id, tipo, valor, data_lancamento) "
                                + "values (?, ?, ?, 'despesa', 0, current_date)",
                        usuarioId, contaId, categoriaId));

        assertThat(erro.getMessage()).contains("lancamento_valor_positivo");
    }
}
