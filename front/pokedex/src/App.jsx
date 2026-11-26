import { useCallback, useEffect, useLayoutEffect, useState } from 'react'
import IntroAnimation from './components/IntroAnimation'
import Pokeball from './components/Pokeball'
import ThemeToggle from './components/ThemeToggle'
import PokemonList from './components/PokemonList'
import PokemonDetails from './components/PokemonDetails'
import PokemonForm from './components/PokemonForm'
import DeletePokemonModal from './components/DeletePokemonModal'
import SearchBar from './components/SearchBar'
import TypeFilter from './components/TypeFilter'
import TrainerList from './components/TrainerList'
import ViewTabs from './components/ViewTabs'
import { createPokemon, deletePokemon, getPokedex, getPokemon, updatePokemon } from './services/api'
import { readStorage, writeStorage } from './utils/storage'
import './App.css'
import './themes/classic.css'
import './themes/modern.css'

// Quem pede menos animação no sistema não vê a intro
const prefersReducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches

function App() {
  const [theme, setTheme] = useState(() => (readStorage('theme') === 'modern' ? 'modern' : 'classic'))
  const [showIntro, setShowIntro] = useState(!prefersReducedMotion)
  const [introPokemon, setIntroPokemon] = useState(null)
  const [search, setSearch] = useState('')
  const [selectedType, setSelectedType] = useState(null)
  const [view, setView] = useState('pokedex')
  const [selectedId, setSelectedId] = useState(null)
  // Lista que as setas da Pokédex percorrem: a lista filtrada ou o time do treinador
  const [browseIds, setBrowseIds] = useState([])

  // Dados vindos da API (Spring Boot + MongoDB), no lugar do antigo pokedex-data.json
  const [data, setData] = useState({ types: [], pokemon: [], trainers: [] })
  const [status, setStatus] = useState('loading') // loading | ready | error
  const [loadError, setLoadError] = useState(null)

  // Cadastro/edição (formPokemon: null = novo) e exclusão
  const [formOpened, setFormOpened] = useState(false)
  const [formPokemon, setFormPokemon] = useState(null)
  const [pokemonToDelete, setPokemonToDelete] = useState(null)

  // O tema vai no <html> para valer também no modal (que o Mantine renderiza fora do App)
  useLayoutEffect(() => {
    document.documentElement.dataset.theme = theme
    writeStorage('theme', theme)
  }, [theme])

  const loadPokedex = useCallback(async () => {
    const result = await getPokedex()
    setData(result)
    return result
  }, [])

  // Carrega tudo da API ao abrir a página
  useEffect(() => {
    let ignore = false
    getPokedex()
      .then((result) => {
        if (ignore) return
        setData(result)
        setStatus('ready')
        if (result.pokemon.length > 0) {
          setIntroPokemon(result.pokemon[Math.floor(Math.random() * result.pokemon.length)])
        } else {
          setShowIntro(false)
        }
      })
      .catch((error) => {
        if (ignore) return
        setLoadError(error.message)
        setStatus('error')
        setShowIntro(false)
      })
    return () => {
      ignore = true
    }
  }, [])

  // Ao abrir um Pokémon, consulta os detalhes atualizados em GET /api/pokemons/{id}
  useEffect(() => {
    if (selectedId === null) return
    let ignore = false
    getPokemon(selectedId)
      .then((fresh) => {
        if (ignore) return
        setData((current) => ({
          ...current,
          pokemon: current.pokemon.map((pokemon) => (pokemon.id === fresh.id ? fresh : pokemon)),
        }))
      })
      .catch((error) => {
        // Alguém excluiu esse Pokémon nesse meio-tempo: recarrega a lista e fecha a Pokédex
        if (!ignore && error.status === 404) {
          setSelectedId(null)
          loadPokedex().catch(() => {})
        }
      })
    return () => {
      ignore = true
    }
  }, [selectedId, loadPokedex])

  const finishIntro = useCallback(() => setShowIntro(false), [])

  const pokemons = data.pokemon
  const pokemonById = new Map(pokemons.map((pokemon) => [pokemon.id, pokemon]))

  // Junta cada treinador com os dados completos dos seus Pokémon (a API só traz os IDs)
  const trainers = data.trainers.map((trainer) => ({
    ...trainer,
    team: trainer.pokemonIds.map((id) => pokemonById.get(id)).filter(Boolean),
  }))

  // Só os tipos que algum Pokémon realmente tem (a API também traz "Typeless" e "Dark", sem nenhum)
  const availableTypes = data.types.filter((type) =>
    pokemons.some((pokemon) => pokemon.types.some((t) => t.id === type.id)),
  )

  // No formulário dá para escolher qualquer tipo real (menos o "Typeless")
  const formTypes = data.types.filter((type) => type.name !== 'Typeless')

  // Estado derivado: a lista filtrada é calculada a partir da busca e do tipo, sem useState próprio
  const term = search.trim().toLowerCase().replace('#', '')
  const filteredPokemons = pokemons.filter((pokemon) => {
    const matchesSearch =
      pokemon.name.toLowerCase().includes(term) || String(pokemon.id).includes(term)
    const matchesType =
      selectedType === null || pokemon.types.some((type) => type.id === selectedType)
    return matchesSearch && matchesType
  })

  const selectedPokemon = pokemonById.get(selectedId) ?? null

  function openPokemon(id, ids) {
    setSelectedId(id)
    setBrowseIds([...new Set(ids)]) // sem repetidos (ex.: os 3 Venonat do Koga)
  }

  // Anterior/próximo dando a volta no começo e no fim da lista
  function showNeighbor(step) {
    const ids = browseIds.filter((id) => pokemonById.has(id))
    if (ids.length === 0) return
    const index = ids.indexOf(selectedId)
    const next = (index + step + ids.length) % ids.length
    setSelectedId(ids[next])
  }

  function clearFilters() {
    setSearch('')
    setSelectedType(null)
  }

  function openCreateForm() {
    setFormPokemon(null)
    setFormOpened(true)
  }

  function openEditForm(pokemon) {
    setFormPokemon(pokemon)
    setFormOpened(true)
  }

  // POST (novo) ou PUT (edição); depois recarrega os dados da API e mostra o Pokémon salvo
  async function savePokemon(payload) {
    const saved = formPokemon ? await updatePokemon(formPokemon.id, payload) : await createPokemon(payload)
    setFormOpened(false)
    const result = await loadPokedex()
    if (!formPokemon) {
      // Pokémon novo: limpa os filtros para ele aparecer na lista e abre a Pokédex dele
      clearFilters()
      setView('pokedex')
      openPokemon(saved.id, result.pokemon.map((pokemon) => pokemon.id))
    }
  }

  // DELETE; depois recarrega (a API também tira o Pokémon dos times dos treinadores)
  async function confirmDelete(pokemon) {
    await deletePokemon(pokemon.id)
    setPokemonToDelete(null)
    setSelectedId(null)
    setBrowseIds((ids) => ids.filter((id) => id !== pokemon.id))
    await loadPokedex()
  }

  function renderContent() {
    if (status === 'loading') {
      return (
        <div className="load-state">
          <Pokeball className="brand-icon" />
          <p>Carregando Pokémon da API...</p>
        </div>
      )
    }

    if (status === 'error') {
      return (
        <div className="empty">
          <p>{loadError}</p>
          <button type="button" className="filter-button active" onClick={() => window.location.reload()}>
            Tentar de novo
          </button>
        </div>
      )
    }

    if (view === 'trainers') {
      return (
        <>
          <p className="result-count">{trainers.length} treinadores de Kanto</p>
          <TrainerList trainers={trainers} theme={theme} onSelectPokemon={openPokemon} />
        </>
      )
    }

    return (
      <>
        <div className="toolbar">
          <SearchBar value={search} onChange={setSearch} />
          <TypeFilter types={availableTypes} selected={selectedType} onSelect={setSelectedType} />
        </div>

        <div className="toolbar-actions">
          <p className="result-count">{filteredPokemons.length} Pokémon encontrados</p>
          <button type="button" className="filter-button active" onClick={openCreateForm}>
            + Novo Pokémon
          </button>
        </div>

        {filteredPokemons.length === 0 ? (
          <div className="empty">
            <p>Nenhum Pokémon encontrado com esses filtros.</p>
            <button type="button" className="filter-button active" onClick={clearFilters}>
              Limpar filtros
            </button>
          </div>
        ) : (
          <PokemonList
            pokemons={filteredPokemons}
            theme={theme}
            onSelect={(id) => openPokemon(id, filteredPokemons.map((pokemon) => pokemon.id))}
          />
        )}
      </>
    )
  }

  return (
    <>
      {showIntro && introPokemon && (
        <IntroAnimation pokemon={introPokemon} theme={theme} onFinish={finishIntro} />
      )}

      <header className="app-header">
        <div className="app-header-inner">
          <div className="brand">
            <Pokeball className="brand-icon" />
            <div>
              <h1>Pokédex</h1>
              <p>{status === 'ready' ? `${pokemons.length} Pokémon cadastrados` : 'Conectando à API...'}</p>
            </div>
          </div>
          <ViewTabs view={view} onChange={setView} />
          <ThemeToggle theme={theme} onChange={setTheme} />
        </div>
      </header>

      <main className="app">{renderContent()}</main>

      <PokemonDetails
        pokemon={selectedPokemon}
        theme={theme}
        onClose={() => setSelectedId(null)}
        onPrev={() => showNeighbor(-1)}
        onNext={() => showNeighbor(1)}
        onEdit={openEditForm}
        onDelete={setPokemonToDelete}
      />

      <PokemonForm
        opened={formOpened}
        pokemon={formPokemon}
        types={formTypes}
        onClose={() => setFormOpened(false)}
        onSubmit={savePokemon}
      />

      <DeletePokemonModal
        pokemon={pokemonToDelete}
        onClose={() => setPokemonToDelete(null)}
        onConfirm={confirmDelete}
      />
    </>
  )
}

export default App
