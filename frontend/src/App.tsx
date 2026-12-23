import Caixa from './pages/Caixa';

export default function App() {
  return (
    <>
      <header className="topo">
        <div className="topo-conteudo">
          <span className="marca">Banco Konoha</span>
          <span className="demo">Demonstração. Clientes e valores são fictícios.</span>
        </div>
      </header>
      <main><Caixa /></main>
      <footer><a href="/api/docs">Documentação da API</a></footer>
    </>
  );
}
