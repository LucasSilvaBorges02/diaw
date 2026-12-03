package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "secretarias")
public class Secretaria extends Usuario {

    public Secretaria() {
    }

    public Secretaria(String nome, String login, String senha) {
        super(nome, login, senha);
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.SECRETARIA;
    }
}
