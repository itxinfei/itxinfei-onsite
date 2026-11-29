export function handleControlKeydown(event: KeyboardEvent, action: () => void) {
  if (event.key === 'Enter' && !event.repeat) {
    event.preventDefault()
    action()
  }
  else if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
  }
}

export function handleControlKeyup(event: KeyboardEvent, action: () => void) {
  if (event.key === ' ' || event.code === 'Space') {
    event.preventDefault()
    if (!event.repeat)
      action()
  }
}
