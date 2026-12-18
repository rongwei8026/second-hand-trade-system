<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import { connectSocket, closeSocket } from './utils/socket'

function connect() {
  connectSocket()
}

onMounted(() => {
  connect()
  window.addEventListener('socket-connect', connect)
})

onBeforeUnmount(() => {
  window.removeEventListener('socket-connect', connect)
  closeSocket()
})
</script>

<template>
  <router-view />
</template>
