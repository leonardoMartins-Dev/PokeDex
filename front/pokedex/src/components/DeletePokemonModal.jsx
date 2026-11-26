import { useState } from 'react'
import { Modal } from '@mantine/core'
import { formatId } from '../utils/pokemon'
import './PokemonForm.css'

// Confirmação antes de excluir um Pokémon pela API
function DeletePokemonModal({ pokemon, onClose, onConfirm }) {
  const [deleting, setDeleting] = useState(false)
  const [error, setError] = useState(null)

  // Guarda o último Pokémon para o texto não sumir durante a animação de fechar
  const [lastPokemon, setLastPokemon] = useState(pokemon)
  if (pokemon && pokemon !== lastPokemon) {
    setLastPokemon(pokemon)
    setError(null)
    setDeleting(false)
  }
  const current = pokemon ?? lastPokemon

  async function handleConfirm() {
    setDeleting(true)
    setError(null)
    try {
      await onConfirm(current)
    } catch (err) {
      setError(err.message)
      setDeleting(false)
    }
  }

  return (
    <Modal
      opened={pokemon !== null}
      onClose={onClose}
      title="Excluir Pokémon"
      centered
      classNames={{ content: 'form-modal', header: 'form-modal-header', title: 'form-modal-title', close: 'form-modal-close' }}
      overlayProps={{ backgroundOpacity: 0.7, blur: 4 }}
    >
      {current && (
        <div className="pokemon-form">
          <p>
            Tem certeza que deseja excluir <strong>{current.name}</strong> ({formatId(current.id)})? Ele também será
            removido dos times dos treinadores.
          </p>
          {error && (
            <p className="form-api-error" role="alert">
              {error}
            </p>
          )}
          <div className="form-actions">
            <button type="button" className="filter-button" onClick={onClose} disabled={deleting} data-autofocus>
              Cancelar
            </button>
            <button type="button" className="filter-button active danger" onClick={handleConfirm} disabled={deleting}>
              {deleting ? 'Excluindo...' : 'Excluir'}
            </button>
          </div>
        </div>
      )}
    </Modal>
  )
}

export default DeletePokemonModal
