package centro;

import java.time.LocalDate;

import equipamentos.Equipamento;
import excessoes.CentroRecursosException;
import usuarios.Usuario;

public class Emprestimo {
    private final Usuario usuario;
    private final Equipamento equipamento;
    private final LocalDate dataRetirada;
    private final LocalDate dataDevolucaoPrev;
    private LocalDate dataDevolucaoEfe;

    public Emprestimo(Usuario usuario, Equipamento equipamento, LocalDate dataRetirada) throws CentroRecursosException{
        if (dataRetirada == null){
            throw new CentroRecursosException("A data nao pode ser nula");
        }

        if (equipamento == null){
            throw new CentroRecursosException("Campo equipamento vazio");
        }

        if (usuario == null){
            throw new CentroRecursosException("Campo usuario vazio");
        }

        this.dataRetirada = dataRetirada;
        this.dataDevolucaoPrev = dataRetirada.plusDays(equipamento.getPrazo());
        this.usuario = usuario;
        this.equipamento = equipamento;
        this.dataDevolucaoEfe = null;
    }

    // Retorna se o emprestimo ainda esta aberto
    public boolean isAberto(){
        if (dataDevolucaoEfe == null){
            return true;
        }

        return false;
    }

    // Consultas
    public Usuario cUsuarioEmprest(){
        return usuario;
    }

    public Equipamento cEquipaEmprest(){
        return equipamento;
    }

    public LocalDate cDataRetirada(){
        return dataRetirada;
    }

    public LocalDate cDevolucaoPrev(){
        return dataDevolucaoPrev;
    }

    public LocalDate cDevolucaoEfe(){
        return dataDevolucaoEfe;
    }

    // Registros
    public void registDevo(LocalDate dataEfe) throws CentroRecursosException{
        if (dataEfe == null){
            throw new CentroRecursosException("A data de devolucao nao pode ser nula");
        }

        if (!isAberto()){
            throw new CentroRecursosException("A devolucao do emprestimo ja foi realizada");
        }

        if (dataEfe.isBefore(dataRetirada)){
            throw new CentroRecursosException("A devolucao nao pode ser anterior a retirada");
        }

        this.dataDevolucaoEfe = dataEfe;
    }

    public int cDiasAtraso() throws CentroRecursosException{
        if (isAberto()){
            throw new CentroRecursosException("O emprestimo ainda esta aberto");
        }

        if (!dataDevolucaoEfe.isAfter(dataDevolucaoPrev)){
            return 0;
        }

        return (int) (dataDevolucaoEfe.toEpochDay() - dataDevolucaoPrev.toEpochDay());
    }
}
