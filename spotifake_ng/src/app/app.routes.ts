import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';
import { artistGuard } from './services/artist.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./components/login/login').then(m => m.Login)
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./components/shell/shell').then(m => m.Shell),
    children: [
      { path: '', redirectTo: 'home', pathMatch: 'full' },
      {
        path: 'home',
        loadComponent: () => import('./components/home/home').then(m => m.Home)
      },
      {
        path: 'album/:id',
        loadComponent: () => import('./components/album-detail/album-detail').then(m => m.AlbumDetail)
      },
      {
        path: 'artist/:id',
        loadComponent: () => import('./components/artist-detail/artist-detail').then(m => m.ArtistDetail)
      },
      {
        path: 'song/:id',
        loadComponent: () => import('./components/song-detail/song-detail').then(m => m.SongDetail)
      },
      {
        path: 'playlist',
        loadComponent: () => import('./components/playlist/playlist').then(m => m.Playlist)
      },
      {
        path: 'profile',
        loadComponent: () => import('./components/profile/profile').then(m => m.Profile)
      },
      {
        path: 'publish',
        canActivate: [artistGuard],
        loadComponent: () => import('./components/publish/publish').then(m => m.Publish)
      }
    ]
  },
  {
    path: '**',
    redirectTo: 'login'
  }
];
