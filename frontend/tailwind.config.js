/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: '#DC2626', // Deep Red
          hover: '#B91C1C',
        },
        secondary: {
          DEFAULT: '#F5F5F5', // Soft Gray
        },
        accent: {
          DEFAULT: '#FFFFFF', // White
        },
        highlight: {
          DEFAULT: '#FEE2E2', // Light Red
        }
      },
      fontFamily: {
        sans: ['Inter', 'sans-serif'],
      }
    },
  },
  plugins: [],
}
