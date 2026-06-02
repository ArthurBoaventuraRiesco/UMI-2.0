import { useEffect, useState } from "react";
import { DashboardUmidade } from "./components/DashboardUmidade";
import { Footer } from "./components/Footer";
import { FormularioSensor } from "./components/FormularioSensor";
import { Header } from "./components/Header";
import { ListaSensoresUmidade, type FiltroStatus } from "./components/ListaSensoresUmidade";
import { Navbar, type Tela } from "./components/Navbar";
import { RelatorioUmidade } from "./components/RelatorioUmidade";
import type { ISensorUmidade, ISensorUmidadeForm } from "./interfaces/ISensorUmidade";
import { sensorApi } from "./services/sensorApi";

function App() {
  const [sensores, setSensores] = useState<ISensorUmidade[]>([]);
  const [telaAtual, setTelaAtual] = useState<Tela>("dashboard");
  const [filtroStatus, setFiltroStatus] = useState<FiltroStatus>("Todos");
  const [sensorEmEdicao, setSensorEmEdicao] = useState<ISensorUmidade | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [salvando, setSalvando] = useState(false);
  const [mensagem, setMensagem] = useState("");
  const [erro, setErro] = useState("");

  async function carregarSensores() {
    try {
      setCarregando(true);
      setErro("");
      const dados = await sensorApi.listar();
      setSensores(dados);
    } catch (error) {
      setErro(error instanceof Error ? error.message : "Erro ao carregar sensores.");
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregarSensores();
  }, []);

  async function salvarSensor(sensor: ISensorUmidadeForm) {
    try {
      setSalvando(true);
      setErro("");
      setMensagem("");

      if (sensorEmEdicao) {
        await sensorApi.atualizar(sensorEmEdicao.id, sensor);
        setMensagem("Sensor atualizado com sucesso.");
      } else {
        await sensorApi.cadastrar(sensor);
        setMensagem("Sensor cadastrado com sucesso.");
      }

      setSensorEmEdicao(null);
      setTelaAtual("dashboard");
      await carregarSensores();
    } catch (error) {
      setErro(error instanceof Error ? error.message : "Erro ao salvar sensor.");
    } finally {
      setSalvando(false);
    }
  }

  async function atualizarLeitura(sensor: ISensorUmidade) {
    const novaUmidade = Math.floor(Math.random() * 101);

    try {
      setErro("");
      setMensagem("");
      await sensorApi.atualizar(sensor.id, {
        nome: sensor.nome,
        localInstalacao: sensor.localInstalacao,
        umidade: novaUmidade,
      });
      setMensagem(`Leitura do sensor ${sensor.nome} atualizada para ${novaUmidade}%.`);
      await carregarSensores();
    } catch (error) {
      setErro(error instanceof Error ? error.message : "Erro ao atualizar leitura.");
    }
  }

  function editarSensor(sensor: ISensorUmidade) {
    setSensorEmEdicao(sensor);
    setTelaAtual("cadastro");
    setMensagem("");
    setErro("");
  }

  function cancelarEdicao() {
    setSensorEmEdicao(null);
    setTelaAtual("dashboard");
  }

  async function excluirSensor(id: number) {
    const confirmarExclusao = confirm("Deseja realmente excluir este sensor?");

    if (!confirmarExclusao) {
      return;
    }

    try {
      setErro("");
      setMensagem("");
      await sensorApi.excluir(id);
      setMensagem("Sensor excluído com sucesso.");
      await carregarSensores();
    } catch (error) {
      setErro(error instanceof Error ? error.message : "Erro ao excluir sensor.");
    }
  }

  function trocarTela(tela: Tela) {
    if (tela !== "cadastro") {
      setSensorEmEdicao(null);
    }

    setTelaAtual(tela);
    setMensagem("");
    setErro("");
  }

  const totalSensores = sensores.length;
  const sensoresNormais = sensores.filter((sensor) => sensor.status === "Normal").length;
  const sensoresAtencao = sensores.filter((sensor) => sensor.status === "Atenção").length;
  const sensoresCriticos = sensores.filter((sensor) => sensor.status === "Crítico").length;

  const sensoresFiltrados =
    filtroStatus === "Todos"
      ? sensores
      : sensores.filter((sensor) => sensor.status === filtroStatus);

  return (
    <>
      <Header />
      <Navbar telaAtual={telaAtual} alterarTela={trocarTela} />

      <main className="container-fluid px-4 my-4">
        {(mensagem || erro) && (
          <div className={erro ? "alert alert-danger" : "alert alert-success"} role="alert">
            {erro || mensagem}
          </div>
        )}

        <div className="row g-4">
          <aside className="col-12 col-lg-3">
            <section className="p-3 bg-light rounded shadow-sm">
              <h2 className="h5">Sobre o UMI</h2>
              <p>
                O UMI monitora sensores de umidade do solo em pequenas propriedades agrícolas.
                Esta versão usa React no front-end, Java Servlet/JDBC no back-end e PostgreSQL
                para persistir os dados.
              </p>
              <p className="mb-0">
                O status é calculado automaticamente: Normal, Atenção ou Crítico.
              </p>
            </section>
          </aside>

          <section className="col-12 col-lg-9">
            {carregando ? (
              <div className="alert alert-info">Carregando dados do banco...</div>
            ) : (
              <>
                {telaAtual === "dashboard" && (
                  <>
                    <DashboardUmidade
                      totalSensores={totalSensores}
                      sensoresNormais={sensoresNormais}
                      sensoresAtencao={sensoresAtencao}
                      sensoresCriticos={sensoresCriticos}
                    />

                    <ListaSensoresUmidade
                      sensores={sensoresFiltrados}
                      filtroStatus={filtroStatus}
                      alterarFiltroStatus={setFiltroStatus}
                      editarSensor={editarSensor}
                      atualizarLeitura={atualizarLeitura}
                      excluirSensor={excluirSensor}
                    />
                  </>
                )}

                {telaAtual === "cadastro" && (
                  <FormularioSensor
                    sensorEmEdicao={sensorEmEdicao}
                    salvando={salvando}
                    salvarSensor={salvarSensor}
                    cancelarEdicao={cancelarEdicao}
                  />
                )}

                {telaAtual === "relatorio" && <RelatorioUmidade sensores={sensores} />}
              </>
            )}
          </section>
        </div>
      </main>

      <Footer />
    </>
  );
}

export default App;
