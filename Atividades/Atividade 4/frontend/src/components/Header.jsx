import '../css/Header.css'

function Header({ abaAtiva, onTrocarAba, tema, onTrocarTema, totalPokemons }) {
  return (
    <header className="header">
      <div className="header__marca">
        <img src="/pokeball.svg" alt="" className="header__logo" />
        <div>
          <h1>Pokédex</h1>
          <p>{totalPokemons} Pokémon no MongoDB</p>
        </div>
      </div>

      <nav className="header__abas" aria-label="Seções">
        <button
          className={abaAtiva === 'pokedex' ? 'ativa' : ''}
          onClick={() => onTrocarAba('pokedex')}
        >
          🐾 Pokémon
        </button>
        <button
          className={abaAtiva === 'treinadores' ? 'ativa' : ''}
          onClick={() => onTrocarAba('treinadores')}
        >
          🧑‍🚀 Treinadores
        </button>
      </nav>

      <button
        className="header__tema"
        onClick={onTrocarTema}
        aria-label={tema === 'escuro' ? 'Usar tema claro' : 'Usar tema escuro'}
        title={tema === 'escuro' ? 'Tema claro' : 'Tema escuro'}
      >
        {tema === 'escuro' ? '☀️' : '🌙'}
      </button>
    </header>
  )
}

export default Header
