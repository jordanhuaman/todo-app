import React from 'react'

const LoginPage = () => {
  return (
    <div className="w-full max-w-md p-8 bg-[#1a1d23] rounded-lg shadow-lg">
      <h2 className="text-2xl font-bold mb-6 text-center">Login</h2>
      <form className="space-y-4">
        <div>
          <label htmlFor="email" className="block text-sm mb-1">Email</label>
          <input
            type="email"
            id="email"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="you@example.com"
          />
        </div>
        <div>
          <label htmlFor="password" className="block text-sm mb-1">Password</label>
          <input
            type="password"
            id="password"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="********"
          />
        </div>
        <button
          type="submit"
          className="w-full py-2 bg-blue-500 text-white rounded hover:bg-blue-600 transition-colors"
        >
          Login
        </button>
      </form>
      <p className="mt-4 text-center text-sm">
        Don't have an account?{" "}
        <a href="/register" className="text-blue-400 hover:underline">
          Register
        </a>
      </p>
    </div>
  )
}

export default LoginPage