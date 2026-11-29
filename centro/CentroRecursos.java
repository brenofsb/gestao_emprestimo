package centro;
import equipamentos.*;
import excessoes.CentroRecursosException;
import usuarios.*;
import carga.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CentroRecursos {
    private final List<BateriaPortatil> baterias = new ArrayList<>();
    private final List<Equipamento> equipamentos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Emprestimo> emprestimos = new ArrayList<>();

    public CentroRecursos(){

    }

    // Usuarios
    public void cadastUsuario(Usuario usuario) throws CentroRecursosException{
        if (usuario == null){
            throw new CentroRecursosException("Usuario invalido");
        }

        for (int num = 0; num < usuarios.size(); num++){
            Usuario cadastrado = usuarios.get(num);

            if (cadastrado.getMatricula().equals(usuario.getMatricula())){
                throw new CentroRecursosException("Ja existe um usuario com essa matricula");
            }
        }

        usuarios.add(usuario);
    }

    public Usuario locaUsuario(String matricula) throws CentroRecursosException{
        if (matricula == null || matricula.isBlank()){
            throw new CentroRecursosException("Matricula invalida");
        }

        for (int num = 0; num < usuarios.size(); num++){
            Usuario usuario = usuarios.get(num);

            if (matricula.equals(usuario.getMatricula())){
                return usuario;
            }
        }

        throw new CentroRecursosException("Usuario com matricula: " + matricula + " nao encontrado");
    }

    public void altDepartamentoProfessor(String matricula, String departamento)
            throws CentroRecursosException {
        Usuario usuario = locaUsuario(matricula);

        if (!(usuario instanceof Professor)) {
            throw new CentroRecursosException(
                    "O departamento so pode ser alterado para professores"
            );
        }

        ((Professor) usuario).setDepartamento(departamento);
    }

    // Equipamentos
    public void cadastEquipa(Equipamento equipa) throws CentroRecursosException{
        if (equipa == null){
            throw new CentroRecursosException("Equipamento invalido");
        }

        double patrimonio = equipa.getPatrimonio();

        if (!Double.isFinite(patrimonio) || patrimonio <= 0){
            throw new CentroRecursosException("O patrimonio deve ser positivo e finito");
        }

        for (BateriaPortatil bateria : baterias){
            if (colidePatrimonio(bateria.cCodigo(), patrimonio)){
                throw new CentroRecursosException(
                        "O patrimonio ja esta sendo usado por uma bateria"
                );
            }
        }

        for (int num = 0; num < equipamentos.size(); num++){
            Equipamento cadastrado = equipamentos.get(num);

            if (Double.compare(cadastrado.getPatrimonio(), patrimonio) == 0){
                throw new CentroRecursosException("Ja existe um equipamento com esse patrimonio");
            }
        }

        equipamentos.add(equipa);
    }

    public Equipamento locaEquipa(double patrimonio) throws CentroRecursosException{
        if (!Double.isFinite(patrimonio) || patrimonio <= 0){
            throw new CentroRecursosException("Patrimonio invalido");
        }

        for (int num = 0; num < equipamentos.size(); num++){
            Equipamento equipa = equipamentos.get(num);

            if (Double.compare(patrimonio, equipa.getPatrimonio()) == 0){
                return equipa;
            }
        }

        throw new CentroRecursosException("Equipamento: " + patrimonio + " nao encontrado");
    }

    // Emprestimos
    public Emprestimo cadastEmprest(String matricula, double patrimonio, LocalDate retirada) throws CentroRecursosException{

        Usuario usuario = locaUsuario(matricula);
        Equipamento equipa = locaEquipa(patrimonio);

        if (!usuario.isSituacaoCadastral()){
            throw new CentroRecursosException("O cadastro do usuario esta inativo");
        }

        if (cEmprestAberto(matricula) >= usuario.getLimiteEmprestimo()){
            throw new CentroRecursosException("O usuario atingiu o limite de emprestimos");
        }

        Emprestimo emprest = new Emprestimo(usuario, equipa, retirada);

        equipa.retirarParaEmprestimo();

        emprestimos.add(emprest);

        return emprest;
    }

    public Emprestimo locaEmprest(String matricula, double patrimonio) throws CentroRecursosException{
        Usuario usuario = locaUsuario(matricula);
        Equipamento equipa = locaEquipa(patrimonio);

        for (int num = 0; num < emprestimos.size(); num++){
            Emprestimo emprest = emprestimos.get(num);

            boolean mesmoUsua = emprest.cUsuarioEmprest().getMatricula().equals(usuario.getMatricula());

            boolean mesmoEquipa = Double.compare(emprest.cEquipaEmprest().getPatrimonio(), equipa.getPatrimonio()) == 0;

            if (mesmoUsua && mesmoEquipa && emprest.isAberto()){
                return emprest;
            }
        }

        throw new CentroRecursosException("Nao existe emprestimo em aberto para esse usuario e equipamento");
    }

    public int cEmprestAberto(String matricula) throws CentroRecursosException{
        Usuario usuario = locaUsuario(matricula);
        int quant = 0;

        for (int num = 0; num < emprestimos.size(); num++){
            Emprestimo emprest = emprestimos.get(num);

            boolean mesmoUsua = emprest.cUsuarioEmprest().getMatricula().equals(usuario.getMatricula());

            if (mesmoUsua && emprest.isAberto()){
                quant++;
            }
        }

        return  quant;
    }

    // Devolucoes
    private Emprestimo locaEmprestAberto(double patrimonio) throws CentroRecursosException{
        Equipamento equipa = locaEquipa(patrimonio);

        for (int num = 0; num < emprestimos.size(); num++){
            Emprestimo emprest = emprestimos.get(num);

            boolean mesmoEquipa = Double.compare(emprest.cEquipaEmprest().getPatrimonio(), equipa.getPatrimonio()) == 0;

            if (mesmoEquipa && emprest.isAberto()){
                return emprest;
            }
        }

        throw new CentroRecursosException("Nao existe emprestimo em aberto para esse equipamento");
    }

    public int registDevo(double patrimonio, LocalDate dataEfe, boolean precReparo, Double percentCarga) throws CentroRecursosException{
        Emprestimo emprest = locaEmprestAberto(patrimonio);
        Equipamento equipa = emprest.cEquipaEmprest();

        if (dataEfe == null || dataEfe.isBefore(emprest.cDataRetirada())){
            throw new CentroRecursosException("Data de devolucao invalida");
        }

        Carregavel carregavel = null;

        if (equipa instanceof Carregavel){
            if (percentCarga == null || percentCarga < 0 || percentCarga > 100 || Double.isNaN(percentCarga)){
                throw new CentroRecursosException("Percentual de carga deve estar entre 0 e 100");
            }

            carregavel = (Carregavel) equipa;
        } else if (percentCarga != null){
            throw new CentroRecursosException("Projetores nao recebem percentual de carga");
        }

        if (equipa.getSituacao() != SITUACAO.EMPRESTADO){
            throw new CentroRecursosException("O equipamento nao esta marcado como emprestado");
        }

        if (carregavel != null){
            carregavel.altCargaPercent(percentCarga);
        }

        emprest.registDevo(dataEfe);
        equipa.devolver(precReparo);

        return emprest.cDiasAtraso();
    }

    // Manuntencao
    public void enviarManun(double patrimonio) throws CentroRecursosException{
        locaEquipa(patrimonio).retirarParaManutencao();
    }

    public void retirarManun(double patrimonio) throws CentroRecursosException{
        locaEquipa(patrimonio).encerrarManutencao();
    }

    // Equipamentos carregaveis
    private Carregavel locaEquipamentoCarregavel(double patrimonio) throws CentroRecursosException{
        Equipamento equipa = locaEquipa(patrimonio);

        if (!(equipa instanceof Carregavel)){
            throw new CentroRecursosException("Esse equipamento nao permite operacoes de carga");
        }

        return (Carregavel) equipa;
    }

    public double cCargaEquipamento(double patrimonio) throws CentroRecursosException{
        return locaEquipamentoCarregavel(patrimonio).cCarga();
    }

    public int cTempoCargaEquipamento(double patrimonio) throws CentroRecursosException{
        return locaEquipamentoCarregavel(patrimonio).cTempoMin100();
    }

    public void carregarEquipamentoPorTempo(double patrimonio, int tempo) throws CentroRecursosException{
        locaEquipamentoCarregavel(patrimonio).altCargaTempo(tempo);
    }

    public void altCargaEquipamento(double patrimonio, double percentual) throws CentroRecursosException{
        locaEquipamentoCarregavel(patrimonio).altCargaPercent(percentual);
    }

    // Baterias portateis
    public void cadastBateria(BateriaPortatil bateria) throws CentroRecursosException{
        if (bateria == null){
            throw new CentroRecursosException("Bateria invalida");
        }

        for (int num = 0; num < baterias.size(); num++){
            BateriaPortatil cadastrada = baterias.get(num);

            if (cadastrada.cCodigo().equals(bateria.cCodigo())){
                throw new CentroRecursosException("Ja existe uma bateria com esse codigo");
            }
        }

        for (int num = 0; num < equipamentos.size(); num++){
            Equipamento equipa = equipamentos.get(num);
            if (colidePatrimonio(
                    bateria.cCodigo(), equipa.getPatrimonio())) {
                throw new CentroRecursosException(
                        "O codigo da bateria ja esta sendo usado como patrimonio"
                );
            }
        }
        
        baterias.add(bateria);
    }

    private boolean colidePatrimonio(String codigo, double patrimonio){
        try {
            double codigoNumerico = Double.parseDouble(codigo.trim());
            return Double.isFinite(codigoNumerico)
                    && Double.compare(codigoNumerico, patrimonio) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public BateriaPortatil locaBateria(String codigo) throws CentroRecursosException{
        if (codigo == null || codigo.isBlank()){
            throw new CentroRecursosException("Codigo da bateria invalido");
        }

        String codigoNormalizado = codigo.trim();

        for (int num = 0; num < baterias.size(); num++){
            BateriaPortatil bateria = baterias.get(num);

            if (codigoNormalizado.equals(bateria.cCodigo())){
                return bateria;
            }
        }

        throw new CentroRecursosException("Bateria com codigo: " + codigo + " nao encontrada");
    }

    public double cCargaBateria(String codigo) throws CentroRecursosException{
        return locaBateria(codigo).cCarga();
    }

    public int cTempoCargaBateria(String codigo) throws CentroRecursosException{
        return locaBateria(codigo).cTempoMin100();
    }

    public void chargeBateriaPorTempo(String codigo, int tempo) throws CentroRecursosException{
        locaBateria(codigo).altCargaTempo(tempo);
    }

    public void altCargaBateria(String codigo, double percentual) throws CentroRecursosException{
        locaBateria(codigo).altCargaPercent(percentual);
    }
}
