import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import PetList from '../views/PetList.vue'
import PetDetail from '../views/PetDetail.vue'
import About from '../views/About.vue'
import PublishPet from '../views/PublishPet.vue'
import Admin from '../views/Admin.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/pets',
    name: 'PetList',
    component: PetList
  },
  {
    path: '/pets/:id',
    name: 'PetDetail',
    component: PetDetail
  },
  {
    path: '/publish',
    name: 'PublishPet',
    component: PublishPet
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin
  },
  {
    path: '/about',
    name: 'About',
    component: About
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
