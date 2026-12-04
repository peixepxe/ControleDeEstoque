package org.nacionaltripas.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import org.nacionaltripas.util.Formatos;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("PERECIVEL")
public class ProdutoPerecivel extends Produto {

    private LocalDate dataValidade;

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }

    @Override
    public String getSituacaoValidade() {
        if (dataValidade == null) {
            return "Sem validade informada";
        }
        if (dataValidade.isBefore(LocalDate.now())) {
            return "VENCIDO em " + Formatos.data(dataValidade);
        }
        return "Vence em " + Formatos.data(dataValidade);
    }

    @Override
    public String getTipoDescricao() {
        return "Perecível";
    }
}
