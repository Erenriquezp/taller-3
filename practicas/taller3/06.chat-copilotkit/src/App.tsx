import {
  CopilotChat,
  CopilotKitProvider,
  HttpAgent,
  type CopilotChatLabels,
} from '@copilotkit/react-core/v2'
import '@copilotkit/react-core/v2/styles.css'

const agent = new HttpAgent({
  url: 'http://localhost:8090/agent',
})

const LABELS_ES: Partial<CopilotChatLabels> = {
  chatInputPlaceholder: 'Escribe tu mensaje...',
  welcomeMessageText: '¡Hola! Soy tu asistente virtual. ¿En qué puedo ayudarte hoy?',
  chatDisclaimerText:
    'Este chat es solo para fines de demostración. No compartas información personal o sensible.',
  modalHeaderTitle: 'Asistente Virtual',
}

function App() {
  return (
    <CopilotKitProvider selfManagedAgents={{ default: agent }}>
      <CopilotChat labels={LABELS_ES} />
    </CopilotKitProvider>
  )
}

export default App
