package org.nacionaltripas.service;

import org.nacionaltripas.dao.FornecedorDao;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Fornecedor;

import java.util.List;

public class FornecedorService {

    private final FornecedorDao dao = new FornecedorDao();

    public List<Fornecedor> listar() {
        return dao.listarTodos();
    }

    public Fornecedor salvar(Fornecedor fornecedor) {
        validar(fornecedor);
        if (dao.existePorCnpj(fornecedor.getCnpj(), fornecedor.getId())) {
            throw new NegocioException("Já existe um fornecedor com esse CNPJ.");
        }
        return dao.salvar(fornecedor);
    }

    public void excluir(Fornecedor fornecedor) {
        if (dao.contarProdutos(fornecedor.getId()) > 0) {
            throw new NegocioException("Não é possível excluir: existem produtos ligados a este fornecedor.");
        }
        dao.remover(fornecedor.getId());
    }

    private void validar(Fornecedor f) {
        f.setRazaoSocial(textoLimpo(f.getRazaoSocial()));
        f.setTelefone(textoLimpo(f.getTelefone()));
        f.setEmail(textoLimpo(f.getEmail()));
        f.setCidade(textoLimpo(f.getCidade()));
        f.setEstado(textoLimpo(f.getEstado()).toUpperCase());
        f.setCnpj(textoLimpo(f.getCnpj()).replaceAll("[^0-9]", ""));

        if (f.getRazaoSocial().length() < 3) {
            throw new NegocioException("A razão social deve ter ao menos 3 caracteres.");
        }
        if (!cnpjValido(f.getCnpj())) {
            throw new NegocioException("CNPJ inválido.");
        }
        if (f.getTelefone().replaceAll("[^0-9]", "").length() < 10) {
            throw new NegocioException("Telefone inválido. Informe o DDD e o número.");
        }
        if (!f.getEmail().matches("[A-Za-z0-9._-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}")) {
            throw new NegocioException("E-mail inválido.");
        }
        if (f.getCidade().isEmpty()) {
            throw new NegocioException("Informe a cidade.");
        }
        if (!f.getEstado().matches("[A-Z]{2}")) {
            throw new NegocioException("Estado inválido. Use a sigla com 2 letras (ex.: GO).");
        }
    }

    private String textoLimpo(String texto) {
        return texto == null ? "" : texto.trim();
    }

    // Algoritmo oficial dos dígitos verificadores do CNPJ
    private boolean cnpjValido(String cnpj) {
        if (cnpj.length() != 14 || cnpj.chars().distinct().count() == 1) {
            return false;
        }
        int[] pesos1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        return calcularDigito(cnpj, pesos1) == cnpj.charAt(12) - '0'
                && calcularDigito(cnpj, pesos2) == cnpj.charAt(13) - '0';
    }

    private int calcularDigito(String cnpj, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (cnpj.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}