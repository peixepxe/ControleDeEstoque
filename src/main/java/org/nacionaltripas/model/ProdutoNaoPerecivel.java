package org.nacionaltripas.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("NAO_PERECIVEL")
public class ProdutoNaoPerecivel extends Produto {

    @Override
    public String getSituacaoValidade() {
        return "Não perecível";
    }

    @Override
    public String getTipoDescricao() {
        return "Não perecível";
    }
}