export interface Product {
  id: string
  name: string
  price: number
  compareAt?: number
  image: string
  rating: number
  category: string
  colors: string[]
  sizes: string[]
  description: string
}

const TSHIRT = '/images/product-tshirt.png'
const SHIRT = '/images/product-shirt.png'
const STRIPED = '/images/product-striped.png'

export const products: Product[] = [
  {
    id: 'gradient-graphic-tshirt',
    name: 'Gradient Graphic T-shirt',
    price: 145,
    image: TSHIRT,
    rating: 4.5,
    category: 'Casual',
    colors: ['#4F4631', '#314F4A', '#31344F'],
    sizes: ['Small', 'Medium', 'Large', 'X-Large'],
    description: 'A soft cotton tee with a faded gradient print, cut for an easy everyday fit.'
  },
  {
    id: 'polo-tipping-details',
    name: 'Polo with Tipping Details',
    price: 180,
    image: SHIRT,
    rating: 4.5,
    category: 'Casual',
    colors: ['#2F3E46', '#6B705C', '#1D1D1D'],
    sizes: ['Small', 'Medium', 'Large', 'X-Large'],
    description: 'Piqué cotton polo with contrast tipping on the collar and cuffs.'
  },
  {
    id: 'black-striped-tshirt',
    name: 'Black Striped T-shirt',
    price: 120,
    compareAt: 160,
    image: STRIPED,
    rating: 5,
    category: 'Casual',
    colors: ['#1D1D1D', '#4F4631'],
    sizes: ['Small', 'Medium', 'Large'],
    description: 'A relaxed striped tee in heavyweight cotton with a straight hem.'
  },
  {
    id: 'skinny-fit-jeans',
    name: 'Skinny Fit Jeans',
    price: 240,
    compareAt: 260,
    image: TSHIRT,
    rating: 3.5,
    category: 'Casual',
    colors: ['#314F4A', '#31344F'],
    sizes: ['30', '32', '34', '36'],
    description: 'Stretch denim with a close fit through the leg and a mid-rise waist.'
  },
  {
    id: 'tape-details-tshirt',
    name: 'T-shirt with Tape Details',
    price: 120,
    image: STRIPED,
    rating: 4.5,
    category: 'Casual',
    colors: ['#1D1D1D', '#6B705C'],
    sizes: ['Small', 'Medium', 'Large'],
    description: 'Tonal tape detailing along the shoulders, finished with a ribbed neck.'
  },
  {
    id: 'vertical-striped-shirt',
    name: 'Vertical Striped Shirt',
    price: 212,
    compareAt: 232,
    image: SHIRT,
    rating: 5,
    category: 'Formal',
    colors: ['#2F3E46', '#6B705C'],
    sizes: ['Small', 'Medium', 'Large', 'X-Large'],
    description: 'A crisp poplin shirt with a fine vertical stripe and a regular collar.'
  },
  {
    id: 'checkered-shirt',
    name: 'Checkered Shirt',
    price: 180,
    image: TSHIRT,
    rating: 4.5,
    category: 'Casual',
    colors: ['#4F4631', '#1D1D1D'],
    sizes: ['Small', 'Medium', 'Large'],
    description: 'Brushed flannel check with a soft hand feel and a boxy silhouette.'
  },
  {
    id: 'sleeve-striped-tshirt',
    name: 'Sleeve Striped T-shirt',
    price: 130,
    compareAt: 160,
    image: STRIPED,
    rating: 4.5,
    category: 'Casual',
    colors: ['#1D1D1D', '#31344F'],
    sizes: ['Small', 'Medium', 'Large'],
    description: 'Contrast sleeve stripes on a clean cotton body, made for layering.'
  }
]

export function findProduct(id: string): Product | undefined {
  return products.find((product) => product.id === id)
}

export const newArrivals = products.slice(0, 4)
export const topSelling = products.slice(4, 8)
