<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{ value: number }>()

const stars = computed(() =>
  [1, 2, 3, 4, 5].map((index) => {
    const fill = Math.max(0, Math.min(1, props.value - (index - 1)))
    return { index, fill: `${Math.round(fill * 100)}%` }
  })
)
</script>

<template>
  <div class="rating" :aria-label="`${value} out of 5 stars`">
    <span
      v-for="star in stars"
      :key="star.index"
      class="star"
      :style="{ backgroundImage: `linear-gradient(90deg, #000 ${star.fill}, rgba(0,0,0,0.18) ${star.fill})` }"
      aria-hidden="true"
    >★</span>
  </div>
</template>

<style scoped>
.rating {
  display: inline-flex;
  gap: 2px;
  font-size: 14px;
  line-height: 1;
}

.star {
  background-clip: text;
  -webkit-background-clip: text;
  color: transparent;
}
</style>
