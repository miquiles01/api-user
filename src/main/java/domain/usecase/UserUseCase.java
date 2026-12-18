
package domain.usecase;

import domain.model.User;
import port.input.UserInputPort;
import port.output.UserOutputPort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

public class UserUseCase implements UserInputPort {

    private final UserOutputPort outputPort;

    public UserUseCase(UserOutputPort outputPort) {
        this.outputPort = outputPort;
    }

    @Override
    public User cadastrar(User user) {

        validarCadastro(user);

        user.setDataCadastro(LocalDateTime.now());

        return outputPort.cadastrar(user);
    }

    @Override
    public List<User> buscar() {
        return outputPort.buscar();
    }

    @Override
    public User buscarId(Long id) {

        return outputPort.buscarId(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Usuário não encontrado com ID: " + id
                        )
                );
    }

    @Override
    public User editar(Long id, User edicao) {

        User existing = buscarId(id);

        validarEdicao(edicao, existing);

        if (edicao.getNome() != null) {
            existing.setNome(edicao.getNome().trim());
        }

        if (edicao.getEmail() != null) {
            existing.setEmail(edicao.getEmail().trim());
        }

        if (edicao.getCpf() != null) {
            existing.setCpf(edicao.getCpf());
        }

        if (edicao.getDataNascimento() != null) {
            existing.setDataNascimento(edicao.getDataNascimento());
        }

        return outputPort.cadastrar(existing);
    }

    @Override
    public void deletarPorId(Long id) {

        buscarId(id);

        outputPort.deletarPorId(id);
    }

    private void validarCadastro(User user) {

        if (user.getNome() == null || user.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "Nome não pode ser vazio."
            );
        }

        validarEmail(user.getEmail());
        validarCpf(user.getCpf());

        if (outputPort.verificarEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "Email já está em uso."
            );
        }

        if (user.getCpf() != null &&
                outputPort.verificarCpf(user.getCpf())) {
            throw new IllegalArgumentException(
                    "CPF já está em uso."
            );
        }
    }

    private void validarEdicao(User edicao, User existing) {

        if (edicao.getNome() != null && edicao.getNome().isBlank()) {
            throw new IllegalArgumentException(
                    "Nome não pode ser vazio."
            );
        }

        if (edicao.getEmail() != null) {

            validarEmail(edicao.getEmail());

            if (!edicao.getEmail().equalsIgnoreCase(existing.getEmail())
                    && outputPort.verificarEmail(edicao.getEmail())) {

                throw new IllegalArgumentException(
                        "Email já está cadastrado."
                );
            }
        }

        if (edicao.getCpf() != null) {

            validarCpf(edicao.getCpf());

            if (!edicao.getCpf().equals(existing.getCpf())
                    && outputPort.verificarCpf(edicao.getCpf())) {

                throw new IllegalArgumentException(
                        "CPF já está cadastrado."
                );
            }
        }
    }

    private void validarEmail(String email) {

        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException(
                    "Email inválido."
            );
        }
    }

    private void validarCpf(String cpf) {

        if (cpf != null && !cpf.matches("\\d{11}")) {
            throw new IllegalArgumentException(
                    "CPF deve conter 11 números."
            );
        }
    }
}
