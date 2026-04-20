import React from 'react';

const Logo = ({ className = 'h-8 w-8', pulseColor = '#FFFFFF', ...props }) => (
  <svg
    viewBox="0 0 48 48"
    xmlns="http://www.w3.org/2000/svg"
    role="img"
    aria-label="RedCatalyst logo"
    className={className}
    {...props}
  >
    <path
      d="M24 3 C24 3 7 22 7 32 C7 41.4 14.6 46 24 46 C33.4 46 41 41.4 41 32 C41 22 24 3 24 3 Z"
      fill="currentColor"
    />
    <path
      d="M12 31 H18 L21 25 L25 38 L28 29 L31 33 H36"
      fill="none"
      stroke={pulseColor}
      strokeWidth="2.5"
      strokeLinecap="round"
      strokeLinejoin="round"
    />
  </svg>
);

export default Logo;
