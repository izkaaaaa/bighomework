export const showMessage = (message: string, type: 'success' | 'warning' | 'info' | 'error' = 'info') => {
  const box = document.createElement('div')
  box.className = `app-message app-message-${type}`
  box.textContent = message
  document.body.appendChild(box)
  requestAnimationFrame(() => {
    box.classList.add('app-message-visible')
  })
  setTimeout(() => {
    box.classList.remove('app-message-visible')
    box.addEventListener('transitionend', () => {
      box.remove()
    })
  }, 2200)
}
