import { useEffect, useState } from "react";
import type { ISensorUmidade, ISensorUmidadeForm } from "../interfaces/ISensorUmidade";

interface FormularioSensorProps {
  sensorEmEdicao: ISensorUmidade | null;
  salvando: boolean;
  salvarSensor: (sensor: ISensorUmidadeForm) => Promise<void>;
  cancelarEdicao: () => void;
}

const estadoInicial: ISensorUmidadeForm = {
  nome: "",
  localInstalacao: "",
  umidade: 50,
};

export function FormularioSensor({
  sensorEmEdicao,
  salvando,
  salvarSensor,
  cancelarEdicao,
}: FormularioSensorProps) {
  const [formulario, setFormulario] = useState<ISensorUmidadeForm>(estadoInicial);

  useEffect(() => {
    if (sensorEmEdicao) {
      setFormulario({
        nome: sensorEmEdicao.nome,
        localInstalacao: sensorEmEdicao.localInstalacao,
        umidade: sensorEmEdicao.umidade,
      });
    } else {
      setFormulario(estadoInicial);
    }
  }, [sensorEmEdicao]);

  function atualizarCampo(campo: keyof ISensorUmidadeForm, valor: string): void {
    setFormulario((dadosAtuais) => ({
      ...dadosAtuais,
      [campo]: campo === "umidade" ? Number(valor) : valor,
    }));
  }

  async function enviarFormulario(evento: React.FormEvent<HTMLFormElement>) {
    evento.preventDefault();

    if (!formulario.nome.trim() || !formulario.localInstalacao.trim()) {
      alert("Preencha o nome do sensor e o local de instalação.");
      return;
    }

    if (formulario.umidade < 0 || formulario.umidade > 100) {
      alert("A umidade deve estar entre 0 e 100.");
      return;
    }

    await salvarSensor(formulario);

    if (!sensorEmEdicao) {
      setFormulario(estadoInicial);
    }
  }

  return (
    <section aria-label="Formulário de cadastro e edição de sensor">
      <h2 className="h4 mb-3">
        {sensorEmEdicao ? "Editar sensor" : "Cadastrar novo sensor"}
      </h2>

      <div className="card shadow-sm">
        <div className="card-body">
          <form onSubmit={enviarFormulario}>
            <div className="mb-3">
              <label htmlFor="nome" className="form-label">
                Nome do sensor
              </label>
              <input
                id="nome"
                type="text"
                className="form-control"
                placeholder="Ex: Sensor Horta 01"
                value={formulario.nome}
                onChange={(evento) => atualizarCampo("nome", evento.target.value)}
              />
            </div>

            <div className="mb-3">
              <label htmlFor="localInstalacao" className="form-label">
                Local de instalação
              </label>
              <input
                id="localInstalacao"
                type="text"
                className="form-control"
                placeholder="Ex: Canteiro de alface"
                value={formulario.localInstalacao}
                onChange={(evento) => atualizarCampo("localInstalacao", evento.target.value)}
              />
            </div>

            <div className="mb-3">
              <label htmlFor="umidade" className="form-label">
                Umidade do solo (%)
              </label>
              <input
                id="umidade"
                type="number"
                min="0"
                max="100"
                className="form-control"
                value={formulario.umidade}
                onChange={(evento) => atualizarCampo("umidade", evento.target.value)}
              />
              <div className="form-text">
                O status é calculado automaticamente pelo back-end.
              </div>
            </div>

            <div className="d-flex gap-2 flex-wrap">
              <button type="submit" className="btn btn-success" disabled={salvando}>
                {salvando ? "Salvando..." : sensorEmEdicao ? "Atualizar sensor" : "Cadastrar sensor"}
              </button>

              {sensorEmEdicao && (
                <button
                  type="button"
                  className="btn btn-outline-secondary"
                  onClick={cancelarEdicao}
                >
                  Cancelar edição
                </button>
              )}
            </div>
          </form>
        </div>
      </div>
    </section>
  );
}
