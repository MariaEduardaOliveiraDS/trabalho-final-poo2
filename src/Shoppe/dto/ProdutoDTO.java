package Shoppe.dto;

public class ProdutoDTO {
    private String codigo;
    private String nome;
    private Double peso;       
    private String dimensoes;
    private String empresaResponsavel;
    private Boolean ehFragil;  

    public ProdutoDTO() {}

    public ProdutoDTO(String codigo, String nome, Double peso, String dimensoes, String empresaResponsavel, Boolean ehFragil) {
        this.codigo = codigo;
        this.nome = nome;
        this.peso = peso;
        this.dimensoes = dimensoes;
        this.empresaResponsavel = empresaResponsavel;
        this.ehFragil = ehFragil;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPeso() { return peso; }
    public void setPeso(Double peso) { this.peso = peso; }

    public String getDimensoes() { return dimensoes; }
    public void setDimensoes(String dimensoes) { this.dimensoes = dimensoes; }

    public String getEmpresaResponsavel() { return empresaResponsavel; }
    public void setEmpresaResponsavel(String empresaResponsavel) { this.empresaResponsavel = empresaResponsavel; }

    public Boolean getEhFragil() { return ehFragil; }
    public void setEhFragil(Boolean ehFragil) { this.ehFragil = ehFragil; }

    @Override
    public String toString() {
        String fragilTxt = Boolean.TRUE.equals(ehFragil) ? "SIM" : "NAO";
        return String.format("Produto [%s] %s | Peso: %.2fkg | Dim: %s | Fragil: %s | Empresa: %s",
                codigo, nome, peso, dimensoes, fragilTxt, empresaResponsavel);
    }
}