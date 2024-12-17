# Contributing to Delivery Plugin

Thank you for your interest in contributing to Delivery Plugin! This document provides guidelines and information for contributors.

## Table of Contents
- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [Making Contributions](#making-contributions)
  - [Pull Requests](#pull-requests)
  - [Commits](#commits)
  - [Branch Naming](#branch-naming)
- [Testing](#testing)
- [Documentation](#documentation)
- [Platform-Specific Guidelines](#platform-specific-guidelines)

## Code of Conduct

We expect all contributors to:
- Be respectful and inclusive
- Provide constructive feedback
- Focus on the issue at hand
- Be patient with other contributors

## Getting Started

1. Fork the repository
2. Clone your fork:
```bash
git clone https://github.com/invok3/delivery_plugin.git
```
3. Add the upstream remote:
```bash
git remote add upstream https://github.com/invok3/delivery_plugin.git
```

## Development Setup

### Prerequisites
- Flutter SDK (latest stable version)
- Android Studio / XCode
- Kotlin knowledge (for Android)
- Swift knowledge (for iOS)

### Environment Setup
1. Run `flutter pub get`
2. Set up your IDE with recommended settings:
   - Enable Dart analysis
   - Configure code formatting
   - Install relevant IDE plugins

## Making Contributions

### Pull Requests
1. Create a new branch from `main`
2. Make your changes
3. Test thoroughly
4. Submit a PR with:
   - Clear description of changes
   - Screenshots/videos (if UI changes)
   - Test results
   - Related issue numbers

### Commits
- Use clear, descriptive commit messages
- Format: `type(scope): description`
- Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`
- Example: `feat(android): add custom sound support`

### Branch Naming
- Format: `type/description`
- Example: `feature/android-sound-support`
- Types:
  - `feature/` - New features
  - `fix/` - Bug fixes
  - `docs/` - Documentation
  - `refactor/` - Code refactoring
  - `test/` - Testing

## Testing

### Required Tests
- Unit tests for new functionality
- Integration tests for platform implementations
- Manual testing on:
  - Android: Minimum SDK 21 to latest
  - iOS: Version 12.0 and above

### Test Guidelines
- Write meaningful test descriptions
- Cover edge cases
- Test both success and failure scenarios
- Document test prerequisites

## Documentation

### Required Documentation
- Code comments for complex logic
- README updates for new features
- API documentation updates
- Change log entries

### Documentation Style
- Clear and concise
- Include examples
- Explain "why" not just "what"
- Keep formatting consistent

## Platform-Specific Guidelines

### Android Development
- Follow Kotlin style guide
- Target API level: 21+
- Test on multiple Android versions
- Handle permissions appropriately
- Consider battery optimization
- Document any custom configurations

### iOS Development
- Follow Swift style guide
- Minimum iOS version: 12.0
- Test on different iOS devices
- Handle background modes properly
- Document required capabilities
- Consider privacy implications

## Questions?

Feel free to:
- Open an issue for discussion
- Ask in pull request comments
- Contact maintainers

## License

By contributing, you agree that your contributions will be licensed under the project's MIT License.
