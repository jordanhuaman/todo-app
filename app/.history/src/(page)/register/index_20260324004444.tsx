import React from 'react'

const RegisterPage = () => {
  return (
    <div className="w-full max-w-md p-8 bg-[#1a1d23] rounded-lg shadow-lg">
      <h2 className="text-2xl font-bold mb-6 text-center">Register</h2>
      <form className="space-y-4">
        <div>
          <label htmlFor="name" className="block text-sm mb-1">Name</label>
          <input
            type="text"
            id="name"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="John Doe"
          />
        </div>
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
        <div>
          <label htmlFor="confirmPassword" className="block text-sm mb-1">Confirm Password</label>
          <input
            type="password"
            id="confirmPassword"
            className="w-full px-4 py-2 bg-[#2c3038] rounded border border-gray-600 focus:border-blue-500 focus:outline-none"
            placeholder="********"
          />
        </div>
        <button
          type="submit"
          className="w-full py-2 bg-green-500 text-white rounded hover:bg-green-600 transition-colors"
        >
          Register
        </button>
      </form>
      <p className="mt-4 text-center text-sm">
        Already have an account?{" "}
        <a href="/login" className="text-blue-400 hover:underline">
          Login
        </a>
      </p>
    </div>
  )
}

export default RegisterPage